
import aok.*
import year2015.AoKYear2015
import year2016.AoKYear2016
import year2017.AoKYear2017
import year2018.AoKYear2018
import year2019.AoKYear2019
import year2020.AoKYear2020
import year2022.AoKYear2022
import year2023.AoKYear2023
import year2024.AoKYear2024
import year2025.AoKYear2025
import kotlin.reflect.KClass

// manually register sealed roots here (can't cross package boundaries)
private val years: List<KClass<out Puz<*, *>>> = listOf(
//    AoKYear2015::class,
//    AoKYear2016::class,
//    AoKYear2017::class,
//    AoKYear2018::class,
//    AoKYear2019::class,
    AoKYear2020::class,
//    AoKYear2021::class,
    AoKYear2022::class,
    AoKYear2023::class,
    AoKYear2024::class,
    AoKYear2025::class,
)

fun main(): Unit = with(InputProvider) {
    years.flatMap { it.sealedObjects }
        .sortedWith(compareBy(PuzKey::year, PuzKey::day, PuzKey::variant)).solveAll()
}
