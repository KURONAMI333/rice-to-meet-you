package com.kuronami.ricetomeetyou.village;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;

import com.kuronami.ricetomeetyou.village.VillageFarmPlotConverter.BiomeClimate;
import com.kuronami.ricetomeetyou.village.VillageFarmPlotConverter.CropPlot;
import com.kuronami.ricetomeetyou.village.VillageFarmPlotConverter.PlotCrop;

class VillageFarmPlotConverterTest {

    @Test
    void groupsContiguousPlotsBySameYAndCardinalNeighbors() {
        List<PlotCrop> cells = List.of(
                // Plot A: 2x2 at y=64 with only one cell near water (mixed -> NOT allNearWater)
                new PlotCrop(0, 64, 0, 7, 7, false),
                new PlotCrop(1, 64, 0, 5, 7, true),
                new PlotCrop(0, 64, 1, 3, 7, false),
                new PlotCrop(1, 64, 1, 2, 7, false),
                // Plot B: diagonal single cell adjacent to water (allNearWater == true)
                new PlotCrop(2, 64, 2, 7, 7, true),
                // Plot C: stepped up at y=65 (separate plot, dry)
                new PlotCrop(0, 65, 0, 3, 3, false)
        );
        List<CropPlot> plots = VillageFarmPlotConverter.groupPlots(cells);
        assertEquals(3, plots.size());
        assertEquals(4, plots.get(0).cells().size());
        assertFalse(plots.get(0).allNearWater(), "Partially dry 2-wide plot must not be eligible for water-requiring rice");
        assertEquals(1, plots.get(1).cells().size());
        assertTrue(plots.get(1).allNearWater(), "Fully water-adjacent plot is eligible for rice");
        assertEquals(1, plots.get(2).cells().size());
        assertEquals(65, plots.get(2).minY());
    }

    @Test
    void conversionRateStaysCloseTo50PercentPreservingVanillaHalf() {
        int converted = 0;
        int total = 2000;
        for (int i = 0; i < total; i++) {
            if (VillageFarmPlotConverter.shouldConvertPlot(123456789L, i * 11, 64, i * 17)) {
                converted++;
            }
        }
        double rate = (double) converted / total;
        assertTrue(rate >= 0.45 && rate <= 0.55,
                "Expected ~50% conversion so roughly half of vanilla crops remain, got " + rate);
    }

    @Test
    void biomeAndWaterSelectionReturnsValidKnownCrops() {
        Set<String> waterPicks = new HashSet<>();
        Set<String> coldPicks = new HashSet<>();
        Set<String> warmPicks = new HashSet<>();
        for (int i = 0; i < 200; i++) {
            waterPicks.add(VillageFarmPlotConverter.pickCropForPlot(99L, i * 7, 64, i * 13, BiomeClimate.TEMPERATE, true));
            coldPicks.add(VillageFarmPlotConverter.pickCropForPlot(99L, i * 7, 64, i * 13, BiomeClimate.COLD, true));
            warmPicks.add(VillageFarmPlotConverter.pickCropForPlot(99L, i * 7, 64, i * 13, BiomeClimate.WARM, false));
        }
        assertTrue(waterPicks.contains("rice"), "Water-adjacent temperate village plots should include rice");
        assertFalse(coldPicks.contains("rice"), "Cold snowy/taiga village plots should not grow rice");
        assertTrue(coldPicks.contains("daikon"));
        assertTrue(warmPicks.contains("chili"));
    }

    @Test
    void mapsGrowthAgesProportionally() {
        assertEquals(0, VillageFarmPlotConverter.mapAge(0, 7, 3));
        assertEquals(3, VillageFarmPlotConverter.mapAge(7, 7, 3));
        assertEquals(2, VillageFarmPlotConverter.mapAge(4, 7, 3));
        assertEquals(3, VillageFarmPlotConverter.mapAge(3, 3, 3));
    }
}
