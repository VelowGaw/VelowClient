"""Generate the same UI for the 26.3 extraction API. Never copy performance or game logic here."""
from pathlib import Path
import sys

root = Path(__file__).resolve().parents[1]
output = Path(sys.argv[1]) / 'io/github/velowgaw/velow/ui'
output.mkdir(parents=True, exist_ok=True)
for name in ('Panel', 'Workspace', 'VelowScreen', 'HubScreen', 'HomeScreen', 'HudOverlay', 'HudEditorScreen', 'ModuleSettingsScreen', 'CrosshairPainter', 'LibraryScreen', 'WaypointScreen'):
    source = (root / f'src/main/java/io/github/velowgaw/velow/ui/{name}.java').read_text()
    replacements = {
        'net.minecraft.client.MinecraftClient': 'net.minecraft.client.Minecraft',
        'net.minecraft.client.gui.DrawContext': 'net.minecraft.client.gui.GuiGraphicsExtractor',
        'net.minecraft.client.gui.screen.Screen': 'net.minecraft.client.gui.screens.Screen',
        'net.minecraft.client.gui.screen.narration.NarrationMessageBuilder': 'net.minecraft.client.gui.narration.NarrationElementOutput',
        'net.minecraft.client.gui.widget.PressableWidget': 'net.minecraft.client.gui.components.AbstractButton',
        'net.minecraft.client.gui.widget.ClickableWidget': 'net.minecraft.client.gui.components.AbstractWidget',
        'net.minecraft.client.gui.widget.PressableWidget': 'net.minecraft.client.gui.components.AbstractButton',
        'net.minecraft.client.resource.language.I18n': 'net.minecraft.client.resources.language.I18n',
        'net.minecraft.text.Text': 'net.minecraft.network.chat.Component',
        'net.minecraft.text.OrderedText': 'net.minecraft.util.FormattedCharSequence',
        'OrderedText': 'FormattedCharSequence',
        'net.minecraft.util.Identifier': 'net.minecraft.resources.Identifier',
        'net.minecraft.util.Language': 'net.minecraft.locale.Language',
        'DrawContext': 'GuiGraphicsExtractor', 'MinecraftClient': 'Minecraft',
        'ClickableWidget': 'AbstractWidget', 'PressableWidget': 'AbstractButton',
        'NarrationMessageBuilder': 'NarrationElementOutput',
        'Text.literal': 'Component.literal', 'Text text': 'Component text',
        'static Text ': 'static Component ',
        'Identifier.of(': 'Identifier.fromNamespaceAndPath(',
        '.withFont(FONT)': '.withFont(new net.minecraft.network.chat.FontDescription.Resource(FONT))',
        '.withFont(HEADING)': '.withFont(new net.minecraft.network.chat.FontDescription.Resource(HEADING))',
        '.withFont(PAGE)': '.withFont(new net.minecraft.network.chat.FontDescription.Resource(PAGE))',
        '.withFont(MONO)': '.withFont(new net.minecraft.network.chat.FontDescription.Resource(MONO))',
        '.styled(style ->': '.withStyle(style ->',
        '.textRenderer': '.font', 'textRenderer.': 'font.', 'textRenderer,': 'font,',
        'g.drawText(': 'g.text(', 'g.drawBorder(': 'g.outline(',
        'font.getWidth(': 'font.width(', 'font.trimToWidth(': 'font.substrByWidth(',
        '.reorder(shortened)': '.getVisualOrder(shortened)',
        'isSelected()': 'isHoveredOrFocused()',
        'hovered = isMouseOver(mx,my)': 'isHovered = isMouseOver(mx,my)',
        'appendClickableNarrations': 'updateWidgetNarration',
        'appendDefaultNarrations': 'defaultButtonNarrationText',
        'I18n.translate(': 'I18n.get(', 'clearAndInit()': 'rebuildWidgets()',
        'addDrawableChild(': 'addRenderableWidget(',
        '.getCurrentFps()': '.getFps()', 'client.setScreen(': 'client.gui.setScreen(',
        'client.getSession().getUsername()': 'client.getUser().getName()',
        'c.world': 'c.level', 'c.currentScreen': 'c.gui.screen()', 'c.options.hudHidden': 'c.gui.hud.isHidden()',
        'c.options.getPerspective()==net.minecraft.client.option.Perspective.FIRST_PERSON': 'c.options.getCameraType()==net.minecraft.client.CameraType.FIRST_PERSON',
        'c.textRenderer': 'c.font', 'PressableWidget': 'AbstractButton',
        '.getScaledWidth()': '.getGuiScaledWidth()', '.getScaledHeight()': '.getGuiScaledHeight()',
        'b.onPress()': 'b.onPress(new net.minecraft.client.input.KeyEvent(com.mojang.blaze3d.platform.InputConstants.KEY_RETURN,0,0))',
        '.getFramebufferWidth()': '.getWidth()', '.getFramebufferHeight()': '.getHeight()',
        'client.currentScreen': 'client.gui.screen()',
        'client.options.getMaxFps().getValue()': 'client.options.framerateLimit().get()',
        'client.options.getEnableVsync().getValue()': 'client.options.enableVsync().get()',
        'client.options.hudHidden': 'client.gui.hud.isHidden()',
        '.render(g,': '.extractRenderState(g,',
        'public void render(GuiGraphicsExtractor': 'public void extractRenderState(GuiGraphicsExtractor',
        'g.getMatrices()': 'g.pose()', 'matrices.push()': 'matrices.pushMatrix()',
        'matrices.pop()': 'matrices.popMatrix()',
        'matrices.translate(0,lift,0)': 'matrices.translate(0,lift)',
        'matrices.translate(0,slide,0)': 'matrices.translate(0,slide)',
        'matrices.translate(0,offset,0)': 'matrices.translate(0,offset)',
        'matrices.scale((float)viewport.scaleX(),(float)viewport.scaleY(),1)': 'matrices.scale((float)viewport.scaleX(),(float)viewport.scaleY())',
        'matrices.scale((float)view.scaleX(),(float)view.scaleY(),1)': 'matrices.scale((float)view.scaleX(),(float)view.scaleY())',
        'matrices.scale(scale,scale,1)': 'matrices.scale(scale,scale)',
        'font.wrapLines(': 'font.split(',
        'public void close()': 'public void onClose()', 'this::close': 'this::onClose',
        'void dismiss(){close();}': 'void dismiss(){onClose();}',
        'public boolean shouldPause()': 'public boolean isPauseScreen()',
        'parent.shouldPause()': 'parent.isPauseScreen()',
        'hasShiftDown()': 'shiftDown()',
    }
    for old, new in replacements.items():
        source = source.replace(old,new)
    if name == 'LibraryScreen':
        # WardrobePreview is a native helper, not a generated Screen implementation.
        source = source.replace('modelPreview.extractRenderState(g,', 'modelPreview.render(g,')
    if name == 'Panel':
        source = source.replace('@Override public void onPress() { action.run(); }',
            '@Override public void onPress(net.minecraft.client.input.InputWithModifiers input) { action.run(); }')
        start = source.index('        // Yarn calls this renderButton')
        end = source.index('        private void paint(',start)
        source = source[:start] + '''        @Override protected void extractContents(GuiGraphicsExtractor g, int mx, int my, float delta) {
            paint(g);
        }
''' + source[end:]
    else:
        source = source.replace('public boolean mouseClicked(double x,double y,int button) {',
            'public boolean mouseClicked(net.minecraft.client.input.MouseButtonEvent event,boolean doubleClick) {\n        double x = event.x(), y = event.y(); int button = logicalButton(event.button());')
        source = source.replace('public boolean mouseClicked(double x,double y,int button){',
            'public boolean mouseClicked(net.minecraft.client.input.MouseButtonEvent event,boolean doubleClick) {\n        double x = event.x(), y = event.y(); int button = logicalButton(event.button());')
        source = source.replace('.mouseClicked(x,localY,button)',
            '.mouseClicked(new net.minecraft.client.input.MouseButtonEvent(x,localY,event.buttonInfo()),doubleClick)')
        source = source.replace('.mouseClicked(x,y,button)',
            '.mouseClicked(new net.minecraft.client.input.MouseButtonEvent(x,y,event.buttonInfo()),doubleClick)')
        source = source.replace('super.render(g,mx,my,delta)', 'super.extractRenderState(g,mx,my,delta)')
        source = source.replace('public boolean shouldPause()', 'public boolean isPauseScreen()')
    (output / f'{name}.java').write_text('// Generated from the shared workspace; edit its source, not this file.\n' + source)

