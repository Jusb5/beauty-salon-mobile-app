package com.example.sk.ui.navigation

import com.example.sk.data.model.Master
import com.example.sk.data.model.Service

/**
 * Хранит выбранные услугу и мастера между экранами (в маршрутах передаются только id).
 */
class NavigationState {
    var selectedService: Service? = null
        private set
    var selectedMaster: Master? = null
        private set

    fun selectService(service: Service) {
        selectedService = service
    }

    fun selectMaster(master: Master) {
        selectedMaster = master
    }

    fun serviceFor(id: Long): Service =
        selectedService?.takeIf { it.id == id }
            ?: error("Услуга не выбрана. Вернитесь на экран услуг.")

    fun masterFor(id: Long): Master =
        selectedMaster?.takeIf { it.id == id }
            ?: error("Мастер не выбран.")
}
