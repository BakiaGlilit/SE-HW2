package il.ac.tau.cs.software1.inventory;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import org.junit.jupiter.api.Test;

/*
 * Extra tests for Questions 6 - 7, beyond the course's sanity tests.
 * Local use only: this file is on the extra-tests branch and must NOT be submitted.
 */
class ExtraInventoryTest {

    private static class Item implements Collectible {
        private final float weight;

        Item(float weight) {
            this.weight = weight;
        }

        @Override
        public float getWeight() {
            return weight;
        }

        @Override
        public float getPrice() {
            return 2.0f;
        }
    }

    // ------------------------------------------------------------ Question 6

    @Test
    void q6_exactly100ItemsDoNotGrowTheArray() {
        NaiveInventory inventory = new NaiveInventory();
        for (int i = 0; i < 100; i++) {
            inventory.collect(new Item(1.0f));
        }
        assertEquals(100, inventory.getCurrentCount());
        assertEquals(100, inventory.getCollArr().length);
    }

    @Test
    void q6_growsByDoublingAgainAndAgain() {
        NaiveInventory inventory = new NaiveInventory();
        Item[] items = new Item[401];
        for (int i = 0; i < items.length; i++) {
            items[i] = new Item(0.5f);
            inventory.collect(items[i]);
        }
        assertEquals(401, inventory.getCurrentCount());
        assertEquals(800, inventory.getCollArr().length);
        assertEquals(200.5f, inventory.getTotalWeight());
        for (int i = 0; i < items.length; i++) {
            assertSame(items[i], inventory.getCollArr()[i], "item " + i + " kept its place");
        }
        assertNull(inventory.getCollArr()[401], "unused cells stay empty");
    }

    @Test
    void q6_getCollArrReturnsTheFieldItself() {
        NaiveInventory inventory = new NaiveInventory();
        assertSame(inventory.getCollArr(), inventory.getCollArr());
    }

    @Test
    void q6_differentInventoriesAreIndependent() {
        NaiveInventory a = new NaiveInventory();
        NaiveInventory b = new NaiveInventory();
        a.collect(new Item(3.0f));
        assertEquals(1, a.getCurrentCount());
        assertEquals(0, b.getCurrentCount());
        assertNotSame(a.getCollArr(), b.getCollArr());
    }

    @Test
    void q6_sameItemTwiceIsCountedTwice() {
        NaiveInventory inventory = new NaiveInventory();
        Item item = new Item(2.5f);
        inventory.collect(item);
        inventory.collect(item);
        assertEquals(2, inventory.getCurrentCount());
        assertEquals(5.0f, inventory.getTotalWeight());
    }

    // ------------------------------------------------------------ Question 7

    @Test
    void q7_eachComponentHasItsOwnInventory() {
        InventoryComponent a = new InventoryComponent();
        InventoryComponent b = new InventoryComponent();
        assertNotSame(a.getInventory(), b.getInventory());
        a.getInventory().collect(new Item(1.0f));
        assertEquals(0, b.getInventory().getCurrentCount());
    }

    @Test
    void q7_maxWeightIsPerComponent() {
        InventoryComponent a = new InventoryComponent();
        InventoryComponent b = new InventoryComponent();
        a.setMaxWeight(3.0f);
        assertEquals(3.0f, a.getMaxWeight());
        assertEquals(10.0f, b.getMaxWeight());
    }

    @Test
    void q6_totalWeightCountsEveryItemAfterTheArrayGrows() {
        NaiveInventory inventory = new NaiveInventory();
        for (int i = 0; i < 150; i++) {
            inventory.collect(new Item(i % 2 == 0 ? 0.5f : 2.0f));
        }
        assertEquals(150, inventory.getCurrentCount());
        assertEquals(187.5f, inventory.getTotalWeight());
    }
}
