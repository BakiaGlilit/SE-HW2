package il.ac.tau.cs.software1.pacman;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;

import org.junit.jupiter.api.Test;

import il.ac.tau.cs.software1.inventory.Inventory;
import il.ac.tau.cs.software1.inventory.NaiveInventory;
import il.ac.tau.cs.software1.math.Vector2;

/*
 * Extra tests for Questions 8 - 9, beyond the course's sanity tests.
 * Local use only: this file is on the extra-tests branch and must NOT be submitted.
 */
class ExtraPacmanInventoryTest {

    private static PacmanBonusDot dotAt(int x, int y) {
        return new PacmanBonusDot(new PacmanGridComponent(x, y));
    }

    // ------------------------------------------------------------ Question 8

    @Test
    void q8_everyDotHasTheSameWeightAndPrice() {
        PacmanBonus bonus = dotAt(0, 0); // through the abstract type
        assertEquals(1.0f, bonus.getWeight());
        assertEquals(12.0f, bonus.getPrice());
    }

    // ------------------------------------------------------------ Question 9

    @Test
    void q9_tooHeavyBonusIsLeftExactlyAsItWas() {
        PacmanPlayer player = new PacmanPlayer(new PacmanGridComponent(1, 1));
        player.getInventoryComponent().setMaxWeight(0.5f);
        PacmanBonusDot dot = dotAt(5, 6);
        Vector2 before = dot.getTransformComponent().position;
        float x = before.x;
        float y = before.y;

        player.onHit(dot);

        Vector2 after = dot.getTransformComponent().position;
        assertSame(before, after, "position object not replaced");
        assertEquals(x, after.x);
        assertEquals(y, after.y);
        assertEquals(0, player.getScore());
        assertEquals(0, player.getInventoryComponent().getInventory().getCurrentCount());
        assertFalse(dot.getShouldDelete());
    }

    @Test
    void q9_exactlyMaxWeightIsAllowed() {
        PacmanPlayer player = new PacmanPlayer(new PacmanGridComponent(1, 1));
        player.getInventoryComponent().setMaxWeight(3.0f);
        for (int i = 0; i < 5; i++) {
            player.onHit(dotAt(2 + i, 1));
        }
        Inventory inventory = player.getInventoryComponent().getInventory();
        assertEquals(3, inventory.getCurrentCount());
        assertEquals(3.0f, inventory.getTotalWeight());
        assertEquals(30, player.getScore());
    }

    @Test
    void q9_zeroMaxWeightCollectsNothing() {
        PacmanPlayer player = new PacmanPlayer(new PacmanGridComponent(1, 1));
        player.getInventoryComponent().setMaxWeight(0.0f);
        player.onHit(dotAt(2, 1));
        assertEquals(0, player.getScore());
    }

    @Test
    void q9_collectedBonusIsTheSameObjectInTheInventory() {
        PacmanPlayer player = new PacmanPlayer(new PacmanGridComponent(1, 1));
        PacmanBonusDot dot = dotAt(1, 1);
        player.onHit(dot);
        NaiveInventory inventory = (NaiveInventory) player.getInventoryComponent().getInventory();
        assertSame(dot, inventory.getCollArr()[0]);
    }

    @Test
    void q9_inventoryPositionConstantIsNotChanged() {
        PacmanPlayer player = new PacmanPlayer(new PacmanGridComponent(1, 1));
        PacmanBonusDot dot = dotAt(1, 1);
        player.onHit(dot);
        // even if someone moves the hidden bonus, the inventory position must stay (-100, -100)
        dot.getTransformComponent().position.x = 5.0f;
        Vector2 position = player.getInventoryComponent().getInventoryPosition();
        assertEquals(-100.0f, position.x);
        assertEquals(-100.0f, position.y);
    }

    @Test
    void q9_hittingAWallDoesNotTouchTheInventory() {
        PacmanPlayer player = new PacmanPlayer(new PacmanGridComponent(1, 1));
        player.onHit(new PacmanObstacle(new PacmanGridComponent(0, 1)));
        assertEquals(0, player.getScore());
        assertEquals(0, player.getInventoryComponent().getInventory().getCurrentCount());
    }

    @Test
    void q9_raisingMaxWeightLetsThePlayerCollectMore() {
        PacmanPlayer player = new PacmanPlayer(new PacmanGridComponent(1, 1));
        for (int i = 0; i < 12; i++) {
            player.onHit(dotAt(i, 2));
        }
        assertEquals(100, player.getScore());

        player.getInventoryComponent().setMaxWeight(12.0f);
        player.onHit(dotAt(20, 2));
        player.onHit(dotAt(21, 2));
        player.onHit(dotAt(22, 2));
        assertEquals(120, player.getScore());
        assertEquals(12, player.getInventoryComponent().getInventory().getCurrentCount());
    }
}
