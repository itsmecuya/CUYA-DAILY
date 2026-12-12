package com.cuya.daily

import android.app.Application

class CuyaDailyApplication : Application() {

    val container: CuyaDailyAppContainer by lazy {
        CuyaDailyAppContainer(this)
    }
}
