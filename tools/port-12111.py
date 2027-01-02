"""Adapt shared Yarn sources for the 1.21.11 input, font and deferred-render APIs."""
from pathlib import Path
import sys

root=Path(__file__).resolve().parents[1]
output=Path(sys.argv[1])
# Retired accessory adapters must not survive a cached generated-source directory.
# Only remove output owned by this generator, preserving user files on refusal.
for relative in ('cosmetics/CosmeticRenderer.java', 'cosmetics/CosmeticMeshPart.java'):
    stale = output / 'io/github/velowgaw/velow' / relative
    if stale.exists():
        if not stale.read_text().startswith('// Generated from shared sources;'):
            raise ValueError(f'Refusing to remove unrecognized generated output: {stale}')
        stale.unlink()
sources={}
for directory in ('src/main/java','src/platform/components','src/platform/modern','src/platform/newsign'):
    for file in (root/directory).rglob('*.java'):
        sources[file.relative_to(root/directory)]=file.read_text()
excluded={'FrameMixin','UploadAccess','SpawnerMixin','WeatherMixin','ShadowMixin','SignMixin','BlockDetailMixin','KeyboardMixin','MouseInputMixin','PlayerPartsAccess','SoundMixin','ScreenBase','Textures','CosmeticRenderer','CosmeticMeshPart','WardrobePreview'}
for path,source in sources.items():
    name=path.stem
    if name in excluded:
        stale=output/path
        if stale.exists():
            if not stale.read_text().startswith('// Generated from shared sources;'):
                raise ValueError(f'Refusing to remove unrecognized generated output: {stale}')
            stale.unlink()
        continue
    replacements={
        'EntityRenderDispatcher':'EntityRenderManager',
        'camera.getPos()':'camera.getCameraPos()',
        'item.getWorld()':'item.getEntityWorld()',
        '.getProfile().getId()':'.getProfile().id()',
        '.getGameProfile().getId()':'.getGameProfile().id()',
        'minecart.hasCustomBlock()':'minecart.getContainedBlock() != minecart.getDefaultContainedBlock()',
        'g.drawBorder(':'g.drawStrokedRectangle(',
        'BlockEntityRenderDispatcher':'BlockEntityRenderManager',
        '.getEntityRenderDispatcher()':'.getEntityRenderManager()',
        '.withFont(FONT)':'.withFont(new net.minecraft.text.StyleSpriteSource.Font(FONT))',
        '.withFont(HEADING)':'.withFont(new net.minecraft.text.StyleSpriteSource.Font(HEADING))',
        '.withFont(PAGE)':'.withFont(new net.minecraft.text.StyleSpriteSource.Font(PAGE))',
        '.withFont(MONO)':'.withFont(new net.minecraft.text.StyleSpriteSource.Font(MONO))',
        '.withFont(Identifier.of("velowclient", "badge"))':'.withFont(new net.minecraft.text.StyleSpriteSource.Font(Identifier.of("velowclient", "badge")))',
        'matrices.push()':'matrices.pushMatrix()', 'matrices.pop()':'matrices.popMatrix()',
        'matrices.scale((float)viewport.scaleX(),(float)viewport.scaleY(),1)':'matrices.scale((float)viewport.scaleX(),(float)viewport.scaleY())',
        'matrices.scale((float)view.scaleX(),(float)view.scaleY(),1)':'matrices.scale((float)view.scaleX(),(float)view.scaleY())',
        'matrices.scale(scale,scale,1)':'matrices.scale(scale,scale)',
        'matrices.translate(0,offset,0)':'matrices.translate(0,offset)',
        'hasShiftDown()':'shiftDown()',
        'b.onPress()':'b.onPress(new net.minecraft.client.input.KeyInput(257,0,0))',
        '@Override public void onPress()':'@Override public void onPress(net.minecraft.client.input.AbstractInput input)',
        'public boolean mouseClicked(double x,double y,int button) {':'public boolean mouseClicked(net.minecraft.client.gui.Click event,boolean doubleClick) {\n        double x=event.x(),y=event.y();int button=event.button();',
        'public boolean mouseClicked(double x,double y,int button){':'public boolean mouseClicked(net.minecraft.client.gui.Click event,boolean doubleClick) {\n        double x=event.x(),y=event.y();int button=event.button();',
        '.mouseClicked(x,localY,button)':'.mouseClicked(new net.minecraft.client.gui.Click(x,localY,event.buttonInfo()),doubleClick)',
        '.mouseClicked(x,y,button)':'.mouseClicked(new net.minecraft.client.gui.Click(x,y,event.buttonInfo()),doubleClick)',
        'public static boolean isMenuKey(int key, int scanCode) { return open != null && open.matchesKey(key, scanCode); }':
            'public static boolean isMenuKey(net.minecraft.client.input.KeyInput key) { return open != null && open.matchesKey(key); }',
        'public static boolean supports(Settings.Option option) { return true; }':
            'public static boolean supports(Settings.Option option) { return option != Settings.Option.CHUNKS; }',
        '"category.velowclient"':'category',
    }
    if name=='PlayerPreviewAccess':
        replacements['@Accessor("modelRenderers")']='@Accessor("playerRenderers")'
    if name=='CapeMixin':
        replacements.update({
            'net.minecraft.client.util.SkinTextures':'net.minecraft.entity.player.SkinTextures',
            'method="getSkinTextures"':'method="getSkin"',
            'original.texture(),original.textureUrl(),texture,original.elytraTexture()':
                'original.body(),new net.minecraft.util.AssetInfo.TextureAssetInfo(texture,texture),original.elytra()',
        })
    if name=='PlayerDetailMixin':
        # Descriptor substitutions must run before replacing the unqualified class
        # name; otherwise an invalid client/network/PlayerLikeEntity target survives.
        replacements.update({'Lnet/minecraft/client/network/AbstractClientPlayerEntity;':'Lnet/minecraft/entity/PlayerLikeEntity;',
            'net.minecraft.client.network.AbstractClientPlayerEntity':'net.minecraft.entity.PlayerLikeEntity',
            'AbstractClientPlayerEntity':'PlayerLikeEntity'})
    if name=='ClientTools':
        replacements.update({
            'public static void zoomKey(int key,int scan,int action)':'public static void zoomKey(net.minecraft.client.input.KeyInput key,int action)',
            'zoom.matchesKey(key,scan)':'zoom.matchesKey(key)',
            'import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;':'import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;',
            'HudRenderCallback.EVENT.register((g,delta) -> io.github.velowgaw.velow.ui.HudOverlay.render(g))':
                'HudElementRegistry.addLast(net.minecraft.util.Identifier.of("velowclient","hud"),(g,delta) -> io.github.velowgaw.velow.ui.HudOverlay.render(g))',
        })
        replacements['public static void init() {']='public static void init() {\n        var category=KeyBinding.Category.create(net.minecraft.util.Identifier.of("velowclient","utilities"));'
    if name=='ParticleManagerMixin':
        # Block-break debris moved to ClientWorld; keep ambient creation shared.
        start=source.index('    @Inject(method = "addBlockBreakParticles"')
        end=source.index('    @Inject(method = "addParticle(',start)
        source=source[:start]+source[end:]
    if name=='VelowClient':
        replacements['@Override public void onInitializeClient() {']='@Override public void onInitializeClient() {\n        var category=KeyBinding.Category.create(net.minecraft.util.Identifier.of("velowclient","menu"));'
    if name=='Panel':
        # PressableWidget now accepts an input object and handles click metadata itself.
        source=source.replace('@Override public void onPress()','@Override public void onPress(net.minecraft.client.input.AbstractInput input)')
        start=source.index('        // Yarn calls this renderButton')
        end=source.index('        private void paint(',start)
        source=source[:start]+'''        @Override protected void drawIcon(DrawContext g,int mx,int my,float delta) { paint(g); }
'''+source[end:]
    for old,new in replacements.items():
        source=source.replace(old,new)
    target=output/path
    target.parent.mkdir(parents=True,exist_ok=True)
    target.write_text('// Generated from shared sources; edit the source or adapter.\n'+source)
