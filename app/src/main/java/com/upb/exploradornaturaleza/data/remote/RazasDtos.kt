package com.upb.exploradornaturaleza.data.remote

data class RazasResponseDto(
    val message: Map<String, List<String>>,
    val status: String
)
