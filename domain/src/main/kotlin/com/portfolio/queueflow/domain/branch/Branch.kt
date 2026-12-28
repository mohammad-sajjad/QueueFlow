package com.portfolio.queueflow.domain.branch

data class Branch(
    val id: String,
    val name: String,
    val address: String,
    val services: List<Service>,
    val isOpen: Boolean = true,
) {
    init {
        require(id.isNotBlank())
        require(name.isNotBlank())
    }
}
