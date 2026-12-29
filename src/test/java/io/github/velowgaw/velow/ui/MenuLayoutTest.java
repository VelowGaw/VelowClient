package io.github.velowgaw.velow.ui;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class MenuLayoutTest {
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
}
