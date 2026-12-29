package app.perai

import android.app.Application
import android.content.Context

class PeraiApp : Application() {
    internal val dependencias by lazy { Dependencias(this) }
}

internal val Context.dependencias: Dependencias
    get() = (applicationContext as PeraiApp).dependencias
