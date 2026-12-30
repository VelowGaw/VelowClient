package io.github.velowgaw.velow.ui;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class MenuLayoutTest {
    @Test void modulesShortcutHasSpaceBetweenStatusAndTouchScrollAtAllMenuWidths() {
        for(int width=360;width<=960;width++) {
            var layout=MenuLayout.of(width,240);
            assertTrue(layout.modulesWidth()>=90);
            assertTrue(layout.modulesX()>=layout.body());
            if(layout.footerWidth()>0)assertTrue(layout.body()+layout.footerWidth()+6<=layout.modulesX());
            assertTrue(layout.modulesX()+layout.modulesWidth()<=layout.left()+layout.width()-138);
        }
    }
    @Test void panelAndAllSixPlayerControlsFitAtSupportedGuiSizes() {
        for (var size : new int[][]{{360,240},{640,360},{427,240},{960,540}}) {
            var l = MenuLayout.of(size[0],size[1]);
            assertTrue(l.left() >= 0); assertTrue(l.top() >= 0);
            assertTrue(l.left() + l.width() <= size[0]); assertTrue(l.top() + l.height() <= size[1]);
            assertTrue(l.content() >= 200);
            assertTrue(l.rowTop() + l.stride(6) * 6 <= l.rowBottom());
            assertEquals(0,l.scroll(1000,6,l.stride(6)));
        }
    }
    @Test void longPagesScrollExactlyToTheLastRow() {
        var l = MenuLayout.of(360,240);
        int count = 10,s = l.stride(count),scroll = l.scroll(Integer.MAX_VALUE,count,s);
        assertEquals(l.rowBottom(),l.rowTop() + count * s - scroll);
        assertEquals(0,l.scroll(-1000,count,s));
    }
    @Test void rowInputExcludesTheSidebarHeaderFooterAndRightMargin() {
        for (var size : new int[][]{{360,240},{640,360},{427,240},{960,540}}) {
            var l = MenuLayout.of(size[0],size[1]);
            assertTrue(l.containsRows(l.body(),l.rowTop()));
            assertTrue(l.containsRows(l.body() + l.content() - .5,l.rowBottom() - .5));
            assertFalse(l.containsRows(l.body() - .5,l.rowTop()));
            assertFalse(l.containsRows(l.body() + l.content(),l.rowTop()));
            assertFalse(l.containsRows(l.body(),l.rowTop() - .5));
            assertFalse(l.containsRows(l.body(),l.rowBottom()));
        }
    }
    @Test void searchFpsNavigationAndTouchScrollFitDesktopAndPhone() {
        for (var size : new int[][]{{320,240},{360,240},{427,240},{640,360},{960,540},{360,640}}) {
            var l = MenuLayout.of(size[0],size[1]);
            assertTrue(l.searchX() >= l.body());
            assertTrue(l.searchX() + l.searchWidth() <= l.fpsX() - 8);
            assertTrue(l.fpsX() + 62 <= l.body() + l.content());
            assertTrue(l.searchY() + 20 < l.rowTop());
            assertTrue(l.navY(7) + l.navStride() < l.top() + l.height() - 32);
            int scroll = l.scroll(Integer.MAX_VALUE,10,l.stride(10));
            assertEquals(Math.max(0,10 * l.stride(10) - l.viewport()),scroll);
            assertTrue(l.rowTop() + 10 * l.stride(10) - scroll <= l.rowBottom());
            if (scroll > 0) assertEquals(l.rowBottom(),l.rowTop() + 10 * l.stride(10) - scroll);
        }
    }
}
