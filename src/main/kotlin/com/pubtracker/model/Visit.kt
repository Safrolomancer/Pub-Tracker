package com.pubtracker.model

import java.time.LocalDate

data class Visit(
    val id: Int,
    val userId: Int,
    val pubId: Int,
    val date: LocalDate? = null,
    val rating: Int? = null,
)
