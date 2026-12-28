package com.portfolio.queueflow.domain.branch


/**
 * Author: MOHAMMAD SAJJAD
 * Email: MOHAMMADSAJJAD679@gmail.com
 * Date: 24/12/26
 * Description: Service class.
 */
data class Service(
    val id: String,
    val name: String,
    val averageMinutes: Int,
    val remoteEligible: Boolean = true,
) {
    init {
        require(id.isNotBlank())
        require(name.isNotBlank())
        require(averageMinutes > 0)
    }
}
