package io.github.velowgaw.velow.ui;

import io.github.velowgaw.velow.Appearance;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class MenuViewportTest {
    @Test void changingMinecraftGuiScaleNeverChangesPhysicalMenuSizeOrPosition() {
        for (int percent = 60; percent <= 160; percent += 10) {
            var reference = MenuViewport.of(1280,720,1280,720,percent);
            var layout = MenuLayout.of(reference.width(),reference.height());
            for (var gui : new int[][]{{1280,720},{640,360},{427,240},{320,180}}) {
                var view = MenuViewport.of(1280,720,gui[0],gui[1],percent);
                assertEquals(reference.width(),view.width()); assertEquals(reference.height(),view.height());
                assertEquals(layout.left(),view.localX(layout.left() * view.scaleX()),1e-9);
                assertEquals(layout.top(),view.localY(layout.top() * view.scaleY()),1e-9);
                assertEquals(layout.width() * reference.scaleX(),layout.width() * view.scaleX() * 1280 / gui[0],1e-9);
                assertEquals(layout.height() * reference.scaleY(),layout.height() * view.scaleY() * 720 / gui[1],1e-9);
            }
        }
    }
    @Test void resizeButtonsIncreaseContentScaleAndGrowThePanelUntilItFitsTheWindow() {
        for (var pixels : new int[][]{{720,480},{1280,720},{1920,1080},{3840,2160}}) {
            double lastWidth = 0,lastHeight = 0,lastScale = 0;
            for (int percent = 60; percent <= 160; percent += 10) {
                var view = MenuViewport.of(pixels[0],pixels[1],pixels[0],pixels[1],percent);
                var layout = MenuLayout.of(view.width(),view.height());
                double width = layout.width() * view.scaleX(),height = layout.height() * view.scaleY();
                assertTrue(view.scaleX() > lastScale);
                if (layout.width() == 640) assertTrue(width > lastWidth);
                else assertTrue(width >= pixels[0] * .9);
                if (layout.height() == 380) assertTrue(height > lastHeight);
                else assertTrue(height >= pixels[1] * .9);
                lastWidth = width; lastHeight = height; lastScale = view.scaleX();
            }
        }
    }
    @Test void defaultPanelLeavesSpaceAroundItOnDesktop() {
        var view = MenuViewport.of(1280,720,640,360,Appearance.DEFAULT_UI_SCALE);
        var layout = MenuLayout.of(view.width(),view.height());
        assertTrue(layout.width() * view.scaleX() < 640 * .8);
        assertTrue(layout.height() * view.scaleY() < 360 * .8);
    }
    @Test void allSizesKeepNavigationResizeAndScrollControlsReachable() {
        for (var pixels : new int[][]{{320,180},{360,240},{360,640},{720,480},{1280,720},{1920,1080},{3440,1440}}) {
            for (int percent = 60; percent <= 160; percent += 10) {
                var view = MenuViewport.of(pixels[0],pixels[1],pixels[0],pixels[1],percent);
                assertTrue(view.width() >= 360); assertTrue(view.height() >= 240);
                var layout = MenuLayout.of(view.width(),view.height());
                assertTrue(layout.left() >= 0); assertTrue(layout.top() >= 0);
                assertTrue(layout.left() + layout.width() <= view.width());
                assertTrue(layout.top() + layout.height() <= view.height());
                assertTrue(layout.navY(9) + layout.navStride() <= layout.scaleY() - 4);
                assertTrue(layout.scaleY() + 22 < layout.top() + layout.height() - 32);
                assertTrue(layout.content() >= 200);
                int stride = layout.stride(30),scroll = layout.scroll(Integer.MAX_VALUE,30,stride);
                assertEquals(layout.rowBottom(),layout.rowTop() + 30 * stride - scroll);
            }
        }
    }
    @Test void mouseTouchAndTooltipCoordinatesRoundTripAtEveryScale() {
        for (int percent = 60; percent <= 160; percent += 10) {
            var view = MenuViewport.of(1280,720,427,240,percent);
            for (double x : new double[]{0,10.5,123,view.width() - 1})
                assertEquals(x,view.localX(x * view.scaleX()),1e-9);
            for (double y : new double[]{0,10.5,123,view.height() - 1})
                assertEquals(y,view.localY(y * view.scaleY()),1e-9);
        }
    }
    @Test void scissorRoundingEnclosesRowsWithoutDependingOnMatrixSupport() {
        for (int percent = 60; percent <= 160; percent += 10) {
            var view = MenuViewport.of(1280,720,427,240,percent);
            var layout = MenuLayout.of(view.width(),view.height());
            for (int lift = 0; lift <= 9; lift++) {
                assertTrue(view.screenLeft(layout.body()) <= layout.body() * view.scaleX());
                assertTrue(view.screenRight(layout.body() + layout.content()) >= (layout.body() + layout.content()) * view.scaleX());
                assertTrue(view.screenTop(layout.rowTop() + lift) <= (layout.rowTop() + lift) * view.scaleY());
                assertTrue(view.screenBottom(layout.rowBottom() + lift) >= (layout.rowBottom() + lift) * view.scaleY());
            }
        }
    }
    @Test void invalidSizesAreClampedAndZeroSizedWindowsStayFinite() {
        assertEquals(MenuViewport.of(1280,720,640,360,60),MenuViewport.of(1280,720,640,360,Integer.MIN_VALUE));
        assertEquals(MenuViewport.of(1280,720,640,360,160),MenuViewport.of(1280,720,640,360,Integer.MAX_VALUE));
        var view = MenuViewport.of(0,0,0,0,100);
        assertTrue(view.width() > 0); assertTrue(view.height() > 0);
        assertTrue(Double.isFinite(view.scaleX())); assertTrue(Double.isFinite(view.scaleY()));
        assertTrue(view.scaleX() > 0); assertTrue(view.scaleY() > 0);
    }
}
