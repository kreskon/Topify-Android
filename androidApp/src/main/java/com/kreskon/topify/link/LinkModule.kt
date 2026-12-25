package com.kreskon.topify.link

import com.kreskon.topify.viewModel.SharedLinkReporter
import org.koin.dsl.module

val linkModule =
    module {
        single<SharedLinkReporter> { SharedLinkToast(get()) }
    }
