"""Exercise the exact test-mod convergence policy in Java; execution belongs in Actions."""
from pathlib import Path
import subprocess
import tempfile
import unittest

ROOT = Path(__file__).resolve().parents[2]
SOURCE = ROOT/'src/smoke/shared/io/github/velowgaw/velow/CosmeticRenderCheck.java'

HARNESS = r'''
public final class StageHarness {
    private static void check(boolean condition,String message) {
        if(!condition)throw new AssertionError(message);
    }
    private static void expectFailure(Runnable action,String message) {
        boolean failed=false;
        try { action.run(); } catch(AssertionError expected) { failed=true; }
        check(failed,message);
    }
    private static void sample(StageConvergence gate,int difference) {
        while(!gate.tick()) {}
        gate.sample(difference);
    }
    public static void main(String[] args) {
        var gate=new StageConvergence();
        switch(args[0]) {
            case "stable" -> {
                for(int i=1;i<100;i++)check(!gate.tick(),"control requested too early");
                check(gate.tick(),"first control was not requested at tick 100");
                for(int i=0;i<4;i++)check(!gate.tick(),"duplicate pending capture");
                gate.sample(-1);
                check(!gate.done() && gate.samples()==1 && gate.stable()==0,"first sample counted as comparison");
                sample(gate,0);sample(gate,0);
                check(!gate.done() && gate.stable()==2,"converged before three comparisons");
                sample(gate,0);
                check(gate.done() && gate.samples()==4 && gate.ticks()==400,"stable scene failed to converge");
                check(!gate.tick() && gate.ticks()==400,"completed gate consumed extra tick");
                expectFailure(()->gate.sample(0),"late callback was accepted");
            }
            case "reset" -> {
                sample(gate,-1);sample(gate,96);sample(gate,96);
                check(!gate.done() && gate.stable()==2,"inclusive baseline boundary rejected");
                sample(gate,97);
                check(gate.stable()==0,"moving control did not reset consecutive count");
                sample(gate,96);sample(gate,96);
                check(!gate.done(),"separated stable pairs were incorrectly accumulated");
                sample(gate,96);
                check(gate.done() && gate.ticks()==700,"three new consecutive comparisons failed");
            }
            case "drift" -> {
                boolean timedOut=false;
                try {
                    while(true)if(gate.tick())gate.sample(gate.samples()==0?-1:97);
                } catch(AssertionError expected) {
                    timedOut=expected.getMessage().contains("1200 ticks");
                }
                check(timedOut && !gate.done() && gate.ticks()==1200,"moving scene did not fail at fixed bound");
                check(gate.samples()==11,"capture interval changed or deadline was extended");
            }
            case "pending" -> {
                for(int i=1;i<100;i++)check(!gate.tick(),"early pending control");
                check(gate.tick(),"no first pending control");
                boolean timedOut=false;
                try { while(true)check(!gate.tick(),"pending readback requested a duplicate capture"); }
                catch(AssertionError expected) { timedOut=expected.getMessage().contains("1200 ticks"); }
                check(timedOut && gate.ticks()==1200 && gate.samples()==0,"pending readback escaped deadline");
            }
            case "order" -> {
                expectFailure(()->gate.sample(-1),"unscheduled callback accepted");
                while(!gate.tick()) {}
                expectFailure(()->gate.sample(0),"initial comparison accepted without reference");
                gate.sample(-1);
                while(!gate.tick()) {}
                expectFailure(()->gate.sample(-1),"missing later comparison accepted");
                gate.sample(0);
                check(gate.samples()==2 && gate.stable()==1,"valid callback after rejected input was corrupted");
            }
            default -> throw new AssertionError("Unknown harness scenario");
        }
        System.out.println("passed "+args[0]);
    }
}
'''


class StageConvergenceTest(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.temp = tempfile.TemporaryDirectory()
        cls.addClassCleanup(cls.temp.cleanup)
        cls.folder = Path(cls.temp.name)
        text = SOURCE.read_text()
        begin = '// BEGIN independently compiled stage convergence policy (test mod only).'
        end = '// END independently compiled stage convergence policy.'
        if text.count(begin) != 1 or text.count(end) != 1:
            raise AssertionError('Missing unique production-test policy boundaries')
        policy = text.split(begin, 1)[1].split(end, 1)[0]
        policy = policy.replace('static final class StageConvergence', 'public final class StageConvergence', 1)
        (cls.folder/'StageConvergence.java').write_text(policy)
        (cls.folder/'StageHarness.java').write_text(HARNESS)
        # No skip when javac is missing: workflow setup pins the Java toolchain.
        compiled = subprocess.run(['javac', '--release', '17', 'StageConvergence.java', 'StageHarness.java'],
                                  cwd=cls.folder, text=True, capture_output=True, timeout=60)
        if compiled.returncode:
            raise AssertionError(compiled.stdout+compiled.stderr)

    def run_scenario(self, name):
        result = subprocess.run(['java', '-cp', str(self.folder), 'StageHarness', name],
                                text=True, capture_output=True, timeout=15)
        self.assertEqual(0, result.returncode, result.stdout+result.stderr)
        self.assertEqual('passed '+name, result.stdout.strip())

    def test_stable_controls_need_three_comparisons_after_first_reference(self):
        self.run_scenario('stable')

    def test_existing_pixel_boundary_and_drift_reset_are_preserved(self):
        self.run_scenario('reset')

    def test_continuous_drift_fails_at_fixed_deadline(self):
        self.run_scenario('drift')

    def test_unreturned_capture_cannot_extend_deadline(self):
        self.run_scenario('pending')

    def test_unscheduled_and_missing_reference_callbacks_are_rejected(self):
        self.run_scenario('order')

    def test_gate_wiring_is_native_only_and_retains_original_comparisons(self):
        text = SOURCE.read_text()
        self.assertIn('stageConvergence="26.3".equals(driver.engine())?new StageConvergence():null;', text)
        self.assertLess(text.index('if(stageConvergence!=null && !stageConvergence.done())'),
                        text.index('if(restoring) { writeEvidence();done=true;return true; }'))
        self.assertIn('STAGE_CONVERGENCE_TICK_BUDGET=1200;', text)
        self.assertIn('if(difference>96)throw new AssertionError("Cosmetic fixture is moving:', text)
        self.assertIn('scenario.expect==Expect.HIDDEN && difference>Math.max(64,threshold)', text)
        self.assertIn('Math.abs((p>>16&255)-(q>>16&255))>20', text)
        self.assertIn('fixtureFailure(failure);throw failure;', text)
        self.assertIn('Path.of("cosmetics-stage-check.json")', text)
        native = (ROOT/'next/src/smoke/java/io/github/velowgaw/velow/IntegrationCheck.java').read_text()
        self.assertIn('CosmeticRenderCheck.STAGE_WARMUP_TICKS+CosmeticRenderCheck.STAGE_CONVERGENCE_TICK_BUDGET', native)
        for path in ('src/smoke/java/io/github/velowgaw/velow/IntegrationCheck.java',
                     'late/src/smoke/java/io/github/velowgaw/velow/SmokeClient.java'):
            self.assertNotIn('STAGE_CONVERGENCE_TICK_BUDGET', (ROOT/path).read_text())
        for key in ('requestedMode', 'acknowledgedMode', 'pose', 'client', 'server',
                    'gameTime', 'dayTime', 'overworldClockTime', 'rain', 'thunder', 'skyLight', 'blockLight'):
            self.assertIn('"'+key+'"', native)


if __name__ == '__main__':
    unittest.main()
