package com.kreskon.topify.data.mediaservice

import com.kreskon.topify.domain.manager.DataStoreManager
import com.kreskon.topify.domain.mediaservice.handler.MediaPlayerHandler
import com.kreskon.topify.domain.repository.LocalPlaylistRepository
import com.kreskon.topify.domain.repository.SongRepository
import com.kreskon.topify.domain.repository.StreamRepository
import kotlinx.coroutines.CoroutineScope

expect fun createMediaServiceHandler(
    dataStoreManager: DataStoreManager,
    songRepository: SongRepository,
    streamRepository: StreamRepository,
    localPlaylistRepository: LocalPlaylistRepository,
    coroutineScope: CoroutineScope,
): MediaPlayerHandler