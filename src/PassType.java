enum PassType {
    WEEKDAY_HALF(0), WEEKEND_HALF(0), WEEKDAY_DAY(0), WEEKEND_DAY(0),
    MULTI_DAY(0), RIDES_10(10), RIDES_20(20), RIDES_50(50), RIDES_100(100), SEASON(-1);
    final int rides;
    PassType(int rides) { this.rides = rides; }
}