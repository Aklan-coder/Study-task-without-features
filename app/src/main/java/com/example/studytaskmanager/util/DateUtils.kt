package com.example.studytaskmanager.util

import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

private val formatter = DateTimeFormatter.ofPattern("MMM d, yyyy")

/** Formats epoch millis as e.g. "May 23, 2026" in the device timezone. */
fun formatDate(millis: Long): String =
    Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).toLocalDate().format(formatter)
