package com.netpathapp.application.routes

import kotlinx.serialization.Serializable

@Serializable
data class NetWorthProjection(val initialNetWorth: Int)