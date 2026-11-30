package com.kreskon.topify.domain.data.model.home

import com.kreskon.topify.domain.data.model.home.chart.Chart
import com.kreskon.topify.domain.data.model.mood.Mood
import com.kreskon.topify.domain.utils.Resource

data class HomeDataCombine(
    val home: Resource<Pair<String?, List<HomeItem>>>,
    val mood: Resource<Mood>,
    val chart: Resource<Chart>,
    val newRelease: Resource<List<HomeItem>>,
)