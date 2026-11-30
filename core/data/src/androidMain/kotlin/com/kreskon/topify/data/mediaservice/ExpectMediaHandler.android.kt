package com.kreskon.topify.data.mediaservice


actual fun createMediaServiceHandler(
    dataStoreManager: com.kreskon.topify.domain.manager.DataStoreManager,
    songRepository: com.kreskon.topify.domain.repository.SongRepository,
    streamRepository: com.kreskon.topify.domain.repository.StreamRepository,
    localPlaylistRepository: com.kreskon.topify.domain.repository.LocalPlaylistRepository,
    coroutineScope: kotlinx.coroutines.CoroutineScope,
): com.kreskon.topify.domain.mediaservice.handler.MediaPlayerHandler =
    MediaServiceHandlerImpl(
        dataStoreManager,
        songRepository,
        streamRepository,
        localPlaylistRepository,
        coroutineScope,
    )