package com.example.data

import com.example.data.local.MaintenanceTaskEntity
import com.example.data.local.VehicleProfileEntity
import com.example.util.DateHelper

object MatizDefaults {
    val TASK_CATEGORIES = listOf(
        "Servis i mehanika",
        "Tehnički i dokumenti",
        "Pranje i njega",
        "Gume i podvozje"
    )

    fun defaultProfile(): VehicleProfileEntity = VehicleProfileEntity(
        id = 1,
        modelName = "Daewoo Matiz 2001 (M100)",
        engineSpec = "0.8i F8CV (796 ccm, 38 kW / 52 KS)",
        plateNumber = "ZG-0000-MT",
        vinNumber = "KLA4M11CD1C...",
        currentKm = 145000
    )

    fun defaultTasks(today: String = DateHelper.todayIso()): List<MaintenanceTaskEntity> = listOf(
        MaintenanceTaskEntity(
            id = "oil",
            title = "Zamjena motornog ulja i filtera",
            category = "Servis i mehanika",
            intervalDays = 365,
            intervalKm = 10000,
            lastDoneDate = today,
            lastDoneKm = 145000,
            notes = "2,7 L ulja (5W-30 ili 10W-40) s filterom",
            sortOrder = 1
        ),
        MaintenanceTaskEntity(
            id = "timing",
            title = "Zupčasti remen, natezač i vodena pumpa",
            category = "Servis i mehanika",
            intervalDays = 1825,
            intervalKm = 60000,
            lastDoneDate = today,
            lastDoneKm = 120000,
            notes = "Interferencijski motor — redovito kontrolirati!",
            sortOrder = 2
        ),
        MaintenanceTaskEntity(
            id = "spark",
            title = "Svjećice i kablovi paljenja",
            category = "Servis i mehanika",
            intervalDays = 730,
            intervalKm = 30000,
            lastDoneDate = today,
            lastDoneKm = 140000,
            notes = "NGK BPR5EY-11 / Champion RN9YC4",
            sortOrder = 3
        ),
        MaintenanceTaskEntity(
            id = "brake_fluid",
            title = "Zamjena kočione tekućine (DOT 4)",
            category = "Servis i mehanika",
            intervalDays = 730,
            intervalKm = 40000,
            lastDoneDate = today,
            lastDoneKm = 135000,
            notes = "Svake 2 godine zbog vlage",
            sortOrder = 4
        ),
        MaintenanceTaskEntity(
            id = "coolant",
            title = "Kontrola / zamjena antifriza",
            category = "Servis i mehanika",
            intervalDays = 730,
            intervalKm = 40000,
            lastDoneDate = today,
            lastDoneKm = 135000,
            notes = "Kapacitet sustava: 3,8 L",
            sortOrder = 5
        ),
        MaintenanceTaskEntity(
            id = "tech",
            title = "Tehnički pregled i registracija",
            category = "Tehnički i dokumenti",
            intervalDays = 365,
            intervalKm = null,
            lastDoneDate = DateHelper.addDays(today, -180),
            lastDoneKm = 140000,
            notes = "Prometna, osiguranje, trokut, prsluk, prva pomoć",
            sortOrder = 6
        ),
        MaintenanceTaskEntity(
            id = "wash",
            title = "Pranje automobila (2x mjesečno)",
            category = "Pranje i njega",
            intervalDays = 14,
            intervalKm = null,
            lastDoneDate = today,
            lastDoneKm = 145000,
            notes = "Pranje izvana i iznutra svakih 14 dana",
            sortOrder = 7
        ),
        MaintenanceTaskEntity(
            id = "polish",
            title = "Poliranje i zaštita laka voskom",
            category = "Pranje i njega",
            intervalDays = 120,
            intervalKm = null,
            lastDoneDate = today,
            lastDoneKm = 145000,
            notes = "Zaštita pragova i rubova blatobrana",
            sortOrder = 8
        ),
        MaintenanceTaskEntity(
            id = "tires_season",
            title = "Sezonska zamjena guma (ljeto/zima)",
            category = "Gume i podvozje",
            intervalDays = 180,
            intervalKm = null,
            lastDoneDate = today,
            lastDoneKm = 145000,
            notes = "145/70 R13 ili 155/65 R13",
            sortOrder = 9
        ),
        MaintenanceTaskEntity(
            id = "tire_pressure",
            title = "Provjera tlaka u gumama i tekućine stakla",
            category = "Gume i podvozje",
            intervalDays = 30,
            intervalKm = null,
            lastDoneDate = today,
            lastDoneKm = 145000,
            notes = "1,9 - 2,1 bar (hladne gume)",
            sortOrder = 10
        )
    )
}
