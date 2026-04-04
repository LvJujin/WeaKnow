package me.ljj.weaknow.core.util

object calculator {
    fun calculateWeatherDuration(
        hourlies: List<me.ljj.weaknow.domain.response.Hourly>,
        startIndex: Int,
        keyword: String
    ): Int {
        var duration = 0
        for (i in startIndex until hourlies.size) {
            if (hourlies[i].text.contains(keyword)) {
                duration++
            } else {
                break
            }
        }
        return duration
    }
}