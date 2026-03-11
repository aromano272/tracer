package com.andreromano.tracer

public data class Tracer<T>(
    val entityId: String,
    val entityType: String,
    val fieldName: String,
    val value: T,
//    val date: Long,
)
