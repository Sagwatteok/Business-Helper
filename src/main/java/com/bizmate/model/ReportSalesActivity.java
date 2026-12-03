package com.bizmate.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.TextStyle;
import java.time.temporal.ChronoUnit;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

public class ReportSalesActivity {
    private final Map<DayOfWeek, PeriodSummary> weekdays = new EnumMap<>(DayOfWeek.class);
    private final Map<Integer, PeriodSummary> hours = new TreeMap<>();
    private final Map<String, ChannelSummary> channels = new TreeMap<>();

    public ReportSalesActivity(List<Sale> sales, LocalDate startDate, LocalDate endDate) {
        long days = ChronoUnit.DAYS.between(startDate, endDate) + 1;
        for (DayOfWeek day : DayOfWeek.values()) {
            int offset = Math.floorMod(day.getValue() - startDate.getDayOfWeek().getValue(), 7);
            long occurrences = days / 7 + (offset < days % 7 ? 1 : 0);
            weekdays.put(day, new PeriodSummary(day.getDisplayName(TextStyle.FULL, Locale.KOREAN), occurrences));
        }

        Map<String, Map<List<String>, LocalDateTime>> numberedOrders = new HashMap<>();
        for (Sale sale : sales) {
            LocalDateTime time = sale.getSaleDate();
            String channel = sale.getOrderChannel().trim();
            String orderNo = sale.getOrderNo().trim();
            ChannelSummary channelSummary = channels.computeIfAbsent(channel, ChannelSummary::new);
            weekdays.get(time.getDayOfWeek()).salesAmount += sale.getAmount();
            hourAt(time).salesAmount += sale.getAmount();
            channelSummary.salesAmount += sale.getAmount();

            if (orderNo.isEmpty()) {
                channelSummary.unnumberedOrders++;
                channelSummary.unnumberedSales += sale.getAmount();
                countOrderAt(time);
            } else {
                List<String> orderKey = List.of(time.toLocalDate().toString(), orderNo);
                numberedOrders.computeIfAbsent(channel, key -> new HashMap<>())
                        .merge(orderKey, time, (first, next) -> first.isBefore(next) ? first : next);
            }
        }
        numberedOrders.forEach((channel, orders) -> {
            channels.get(channel).numberedOrders = orders.size();
            orders.values().forEach(this::countOrderAt);
        });
    }

    private PeriodSummary hourAt(LocalDateTime time) {
        return hours.computeIfAbsent(time.getHour(), hour -> new PeriodSummary(String.format(Locale.ROOT, "%02d:00", hour), 0));
    }

    private void countOrderAt(LocalDateTime time) {
        weekdays.get(time.getDayOfWeek()).orderCount++;
        hourAt(time).orderCount++;
    }

    public List<PeriodSummary> getWeekdays() {
        return List.copyOf(weekdays.values());
    }

    public List<PeriodSummary> getHours() {
        return List.copyOf(hours.values());
    }

    public List<ChannelSummary> getChannels() {
        return List.copyOf(channels.values());
    }

    public static class PeriodSummary {
        private final String label;
        private final long days;
        private long salesAmount;
        private long orderCount;

        private PeriodSummary(String label, long days) {
            this.label = label;
            this.days = days;
        }

        public String getLabel() {
            return label;
        }

        public long getDays() {
            return days;
        }

        public long getSalesAmount() {
            return salesAmount;
        }

        public long getOrderCount() {
            return orderCount;
        }

        public BigDecimal getAverageSales() {
            return days == 0 ? null : BigDecimal.valueOf(salesAmount).divide(BigDecimal.valueOf(days), 0, RoundingMode.HALF_UP);
        }

        public BigDecimal getAverageOrders() {
            return days == 0 ? null : BigDecimal.valueOf(orderCount).divide(BigDecimal.valueOf(days), 1, RoundingMode.HALF_UP);
        }
    }

    public static class ChannelSummary {
        private final String channel;
        private long salesAmount;
        private long numberedOrders;
        private long unnumberedOrders;
        private long unnumberedSales;

        private ChannelSummary(String channel) {
            this.channel = channel;
        }

        public String getChannel() {
            return channel;
        }

        public long getSalesAmount() {
            return salesAmount;
        }

        public long getOrderCount() {
            return numberedOrders + unnumberedOrders;
        }

        public long getUnnumberedSales() {
            return unnumberedSales;
        }

        public BigDecimal getAverageOrderAmount() {
            return numberedOrders == 0 ? null : BigDecimal.valueOf(salesAmount - unnumberedSales).divide(BigDecimal.valueOf(numberedOrders), 0, RoundingMode.HALF_UP);
        }
    }
}
