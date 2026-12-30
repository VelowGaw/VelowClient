// Inspect only the user-supplied local JAR. No class loading, code execution or network access.
import {readFileSync} from 'node:fs';
import {createHash} from 'node:crypto';
const jar=process.argv[2];
if(!jar)throw new Error('Usage: bun tools/inventory-fastclient.mjs <local-fastclient.jar>');
function unzip(...args){
  const result=Bun.spawnSync(['unzip',...args],{stdout:'pipe',stderr:'pipe'});
  if(result.exitCode)throw new Error(result.stderr.toString());
  return result.stdout.toString();
}
const metadata=JSON.parse(unzip('-p',jar,'fabric.mod.json'));
const modules=unzip('-Z1',jar).split('\n').filter(path=>/^net\/fastclient\/hud\/modules\/impl\/[^/]+\/[^/$]+\.class$/.test(path))
  .sort().map(path=>({class:path.slice(0,-6).replaceAll('/','.'),group:path.split('/').at(-2),name:path.split('/').at(-1).slice(0,-6)}));
console.log(JSON.stringify({schema:1,source:'user-provided local JAR',file:jar.split('/').at(-1),
  sha256:createHash('sha256').update(readFileSync(jar)).digest('hex'),
  mod:{id:metadata.id,version:metadata.version,minecraft:metadata.depends.minecraft,metadata_license:metadata.license},
  bundled_license:unzip('-p',jar,'LICENSE_fastclient-hud-1.21.11').includes('CC0 1.0 Universal')?'CC0-1.0':'unidentified',
  note:'Metadata and bundled license disagree. Velow implementation uses its own source, fonts and artwork; no FastClient code, assets or remote service is redistributed.',
  module_count:modules.length,modules},null,2));
