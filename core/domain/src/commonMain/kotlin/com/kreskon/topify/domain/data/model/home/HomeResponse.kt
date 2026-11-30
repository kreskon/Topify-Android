package com.kreskon.topify.domain.data.model.home

import com.kreskon.topify.domain.data.model.home.chart.Chart
import com.kreskon.topify.domain.data.model.mood.Mood
import com.kreskon.topify.domain.utils.Resource

data class HomeResponse(
    val homeItem: Resource<ArrayList<HomeItem>>,
    val exploreMood: Resource<Mood>,
    val exploreChart: Resource<Chart>,
)