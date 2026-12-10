package lk.epola.matching.strategy;

import lk.epola.matching.dto.MatchOption;
import lk.epola.matching.dto.OptionLine;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/** The three Strategy classes on small, hand-made markets. */
class StrategiesTest {

    private static final long TOMATO = 1, CARROT = 2, BEANS = 3, ONION = 4;

    private final LowestTotalStrategy lowest = new LowestTotalStrategy();
    private final FewestStallsStrategy fewest = new FewestStallsStrategy();
    private final OneStopStrategy oneStop = new OneStopStrategy();

    private long nextId = 1;

    private StockOffer offer(long seller, String stall, long produce, int price, int qtyKg, int minOrder) {
        return new StockOffer(nextId++, seller, "Seller " + seller, stall, "Stall " + stall, produce,
                "P" + produce, BigDecimal.valueOf(price), qtyKg, minOrder, null);
    }

    private static Basket basket(BigDecimal budget, long... produceAndKg) {
        List<Basket.Line> lines = new ArrayList<>();
        for (int i = 0; i < produceAndKg.length; i += 2) {
            lines.add(new Basket.Line(produceAndKg[i], (int) produceAndKg[i + 1]));
        }
        return new Basket(lines, budget);
    }

    /** The design's market: B-12, A-05, C-03 (has everything), D-02, and farmer Kamal (no stall code). */
    private List<StockOffer> designMarket() {
        return List.of(
                offer(3, "B-12", TOMATO, 190, 400, 10), offer(3, "B-12", CARROT, 245, 150, 10),
                offer(4, "A-05", CARROT, 235, 200, 10), offer(4, "A-05", BEANS, 310, 120, 5),
                offer(5, "C-03", TOMATO, 200, 300, 10), offer(5, "C-03", CARROT, 250, 150, 10),
                offer(5, "C-03", BEANS, 330, 100, 5),
                offer(6, "D-02", BEANS, 300, 60, 10),
                offer(7, null, TOMATO, 180, 250, 20));
    }

    @Test
    @DisplayName("normal basket: lowest total takes the cheapest stall per line, in walking order")
    void normalBasket() {
        Basket b = basket(BigDecimal.valueOf(45_000), TOMATO, 100, CARROT, 50, BEANS, 30);
        List<StockOffer> market = designMarket();

        MatchOption low = lowest.find(b, market);
        assertThat(low.possible()).isTrue();
        assertThat(low.total()).isEqualByComparingTo("38750"); // 100×180 + 50×235 + 30×300
        assertThat(low.stallCount()).isEqualTo(3);
        assertThat(low.route()).containsExactly("A-05", "D-02", "Seller 7"); // farmers (no stall) last

        MatchOption one = oneStop.find(b, market);
        assertThat(one.route()).containsExactly("C-03");
        assertThat(one.total()).isEqualByComparingTo("42400");

        MatchOption few = fewest.find(b, market);
        assertThat(few.stallCount()).isEqualTo(1); // C-03 alone covers the basket, so k = 1 wins
        assertThat(few.lines()).extracting(OptionLine::listingId)
                .containsExactlyInAnyOrderElementsOf(one.lines().stream().map(OptionLine::listingId).toList());
    }

    @Test
    @DisplayName("no single stall has everything: One stop is not possible, Fewest stalls finds the cheapest pair")
    void noOneStopStall() {
        Basket b = basket(null, TOMATO, 100, CARROT, 50, BEANS, 30);
        List<StockOffer> market = List.of(
                offer(3, "B-12", TOMATO, 190, 400, 10), offer(3, "B-12", CARROT, 245, 150, 10),
                offer(4, "A-05", CARROT, 235, 200, 10), offer(4, "A-05", BEANS, 310, 120, 5),
                offer(6, "D-02", BEANS, 300, 60, 10), offer(7, null, TOMATO, 180, 250, 20));

        MatchOption one = oneStop.find(b, market);
        assertThat(one.possible()).isFalse();
        assertThat(one.reason()).isEqualTo("No single stall has everything today");

        MatchOption few = fewest.find(b, market);
        assertThat(few.stallCount()).isEqualTo(2);
        // Pairs that cover everything: B-12+A-05 (40,050), A-05+Kamal (39,050), B-12+... → cheapest pair wins.
        assertThat(few.total()).isEqualByComparingTo("39050");
        assertThat(few.route()).containsExactly("A-05", "Seller 7");
        assertThat(lowest.find(b, market).stallCount()).isEqualTo(3);
    }

    @Test
    @DisplayName("tie on price: more stock wins, then the stall code, so results are repeatable")
    void tieOnPrice() {
        Basket b = basket(null, TOMATO, 50);
        List<StockOffer> market = List.of(
                offer(3, "C-01", TOMATO, 190, 100, 1),
                offer(4, "A-01", TOMATO, 190, 300, 1),
                offer(5, "B-01", TOMATO, 190, 300, 1));
        assertThat(lowest.find(b, market).route()).containsExactly("A-01");
    }

    @Test
    @DisplayName("below the minimum order or not enough stock: that stall cannot serve the line")
    void belowMinimumOrder() {
        StockOffer bigOnly = offer(3, "B-12", TOMATO, 150, 400, 50);
        StockOffer small = offer(4, "A-05", TOMATO, 200, 30, 1);
        Basket.Line twenty = new Basket.Line(TOMATO, 20);
        assertThat(bigOnly.canServe(twenty)).isFalse(); // 20 kg < 50 kg minimum
        assertThat(small.canServe(new Basket.Line(TOMATO, 40))).isFalse(); // only 30 kg free

        MatchOption low = lowest.find(new Basket(List.of(twenty), null), List.of(bigOnly, small));
        assertThat(low.route()).containsExactly("A-05");
        assertThat(low.total()).isEqualByComparingTo("4000");
    }

    @Test
    @DisplayName("over budget: the option still shows, with a negative difference")
    void overBudget() {
        Basket b = basket(BigDecimal.valueOf(10_000), TOMATO, 100);
        MatchOption low = lowest.find(b, List.of(offer(3, "B-12", TOMATO, 190, 400, 1)));
        assertThat(low.withinBudget()).isFalse();
        assertThat(low.budgetDifference()).isEqualByComparingTo("-9000");

        MatchOption noBudget = lowest.find(basket(null, TOMATO, 10), List.of(offer(3, "B-12", TOMATO, 190, 400, 1)));
        assertThat(noBudget.withinBudget()).isNull();
        assertThat(noBudget.budgetDifference()).isNull();
    }

    @Test
    @DisplayName("more than 3 stalls needed: Fewest stalls falls back to the greedy method")
    void greedyFallback() {
        Basket b = basket(null, TOMATO, 10, CARROT, 10, BEANS, 10, ONION, 10);
        List<StockOffer> market = List.of(
                offer(1, "A-01", TOMATO, 100, 50, 1), offer(2, "A-02", CARROT, 100, 50, 1),
                offer(3, "A-03", BEANS, 100, 50, 1), offer(4, "A-04", ONION, 100, 50, 1));
        MatchOption few = fewest.find(b, market);
        assertThat(few.possible()).isTrue();
        assertThat(few.stallCount()).isEqualTo(4);
        assertThat(few.route()).containsExactly("A-01", "A-02", "A-03", "A-04");
    }

    @Test
    @DisplayName("empty basket (nothing available): every strategy says why")
    void emptyBasket() {
        Basket empty = new Basket(List.of(), null);
        for (MatchOption o : List.of(lowest.find(empty, List.of()), fewest.find(empty, List.of()),
                oneStop.find(empty, List.of()))) {
            assertThat(o.possible()).isFalse();
            assertThat(o.reason()).isEqualTo("None of these items are available today");
        }
    }

    @Test
    @DisplayName("groups(): every combination of k sellers, once")
    void groups() {
        assertThat(FewestStallsStrategy.groups(List.of(1L, 2L, 3L, 4L), 2)).hasSize(6);
        assertThat(FewestStallsStrategy.groups(List.of(1L, 2L, 3L, 4L), 3)).hasSize(4);
    }
}
