package com.example.data.model

import kotlin.math.abs

enum class VehicleRideMode(val label: String) {
    DRIVE("Sürüş"),
    PASSENGER("Yolcu")
}

enum class TrafficDensity(
    val label: String,
    val speedMultiplier: Float,
    val meterMultiplier: Float,
    val badgeHex: String
) {
    CALM("Sakin", 1.0f, 1.0f, "#4F6F61"),
    MODERATE("Akıcı", 0.84f, 1.18f, "#C99A4E"),
    RUSH_HOUR("Yoğun Trafik", 0.62f, 1.48f, "#A84A35")
}

enum class TransitStop(
    val label: String,
    val districtHint: String,
    val roadX: Float,
    val roadZ: Float,
    val exitZ: Float
) {
    MODA_EV("Moda Ev Durağı", "Evin önü · Sahil", -2.0f, 9.6f, 7.9f),
    MODA_KAFE("Moda Kafe", "Kafeler Sokağı", -16.0f, 9.6f, 7.9f),
    KITAPCI("Kitapçı Caddesi", "Sahaf & Yayınevleri", 16.0f, 9.6f, 7.9f),
    CAY_BAHCESI("Çay Bahçesi", "Manzara Tepesi", 29.0f, 9.6f, 7.9f),
    ISKELE("Moda İskele", "Vapur Bağlantısı", 0.0f, 10.2f, 13.0f),
    KADIKOY_MERKEZ("Kadıköy Merkez", "Çarşı & Gar Yönü", -34.0f, -10.8f, -12.8f);

    companion object {
        val MINIBUS_LOOP: List<TransitStop> = listOf(
            MODA_KAFE,
            MODA_EV,
            ISKELE,
            KITAPCI,
            CAY_BAHCESI,
            KADIKOY_MERKEZ
        )
    }
}

data class RoadVehicleSpec(
    val type: LuxuryVehicleType,
    val topSpeedKmh: Int,
    val fuelBurnPer100m: Float,
    val wearPer100m: Float,
    val bodyHex: String,
    val subtitle: String
)

val ROAD_VEHICLE_SPECS: Map<LuxuryVehicleType, RoadVehicleSpec> = mapOf(
    LuxuryVehicleType.MOTORCYCLE to RoadVehicleSpec(
        type = LuxuryVehicleType.MOTORCYCLE,
        topSpeedKmh = 68,
        fuelBurnPer100m = 0.7f,
        wearPer100m = 0.45f,
        bodyHex = "#2F6E7E",
        subtitle = "Pratik şehir ulaşımı · düşük yakıt"
    ),
    LuxuryVehicleType.FAMILY_SEDAN to RoadVehicleSpec(
        type = LuxuryVehicleType.FAMILY_SEDAN,
        topSpeedKmh = 92,
        fuelBurnPer100m = 1.25f,
        wearPer100m = 0.35f,
        bodyHex = "#E8EAED",
        subtitle = "Konforlu kabin · günlük sürüş"
    ),
    LuxuryVehicleType.SPORTS_CAR to RoadVehicleSpec(
        type = LuxuryVehicleType.SPORTS_CAR,
        topSpeedKmh = 128,
        fuelBurnPer100m = 2.1f,
        wearPer100m = 0.55f,
        bodyHex = "#C83E3B",
        subtitle = "Hızlı kalkış · yüksek prestij"
    )
)

object TransitCalculator {
    const val MINIBUS_BASE_FARE = 22L
    const val TAXI_OPENING_FARE = 30L
    const val TAXI_PER_METER_RATE = 1.55f
    const val FUEL_COST_PER_PERCENT = 9L
    const val MAINTENANCE_COST_PER_PERCENT = 14L

    fun trafficForTimeMood(mood: TimeMood): TrafficDensity = when (mood) {
        TimeMood.GOLDEN -> TrafficDensity.RUSH_HOUR
        TimeMood.MORNING -> TrafficDensity.MODERATE
        TimeMood.NIGHT -> TrafficDensity.CALM
    }

    fun computeTaxiFare(
        distanceMeters: Float,
        traffic: TrafficDensity,
        openingFare: Long = TAXI_OPENING_FARE
    ): Long {
        val safeDist = distanceMeters.coerceAtLeast(0f)
        val distanceCost = (safeDist * TAXI_PER_METER_RATE * traffic.meterMultiplier).toLong()
        return (openingFare + distanceCost).coerceAtLeast(openingFare)
    }

    fun estimateTaxiFareRange(
        fromX: Float,
        fromZ: Float,
        target: TransitStop,
        traffic: TrafficDensity
    ): Pair<Long, Long> {
        val dist = abs(target.roadX - fromX) + abs(target.roadZ - fromZ)
        val low = computeTaxiFare(dist * 0.9f, traffic)
        val high = computeTaxiFare(dist * 1.25f, traffic)
        return low to high
    }

    fun computeFuelAfterTrip(
        currentPercent: Int,
        distanceMeters: Float,
        spec: RoadVehicleSpec
    ): Int {
        val burn = (distanceMeters.coerceAtLeast(0f) / 100f) * spec.fuelBurnPer100m
        return (currentPercent - burn).toInt().coerceIn(0, 100)
    }

    fun computeMaintenanceAfterTrip(
        currentPercent: Int,
        distanceMeters: Float,
        spec: RoadVehicleSpec
    ): Int {
        val wear = (distanceMeters.coerceAtLeast(0f) / 100f) * spec.wearPer100m
        return (currentPercent - wear).toInt().coerceIn(10, 100)
    }

    fun refuelCost(currentPercent: Int): Long {
        val missing = (100 - currentPercent).coerceIn(0, 100)
        return missing * FUEL_COST_PER_PERCENT
    }

    fun maintenanceCost(currentPercent: Int): Long {
        val missing = (100 - currentPercent).coerceIn(0, 100)
        return missing * MAINTENANCE_COST_PER_PERCENT
    }

    fun nextLoopStopIndex(currentIndex: Int): Int {
        val size = TransitStop.MINIBUS_LOOP.size
        return ((currentIndex % size) + size + 1) % size
    }

    fun nearestStop(x: Float, z: Float): TransitStop =
        TransitStop.MINIBUS_LOOP.minByOrNull { abs(it.roadX - x) + abs(it.roadZ - z) }
            ?: TransitStop.MODA_EV
}
