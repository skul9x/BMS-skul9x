package com.example.bms_skul9x.domain.model

enum class BmsPasswordType {
    CONNECTION, // 4-digit Bluetooth pairing PIN (default 1234)
    ADMIN       // 6-digit Settings authorization PIN (default 123456)
}
