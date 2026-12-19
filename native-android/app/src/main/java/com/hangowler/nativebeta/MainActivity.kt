        when (destination) {
            Destination.Chats -> {
                if (channelsOpen) {
                    ChannelsPanel(api, closeChannels)
                    return@Column
                }
                when {
                    account == null && loading -> LoadingPanel(appText("Getting things ready", activeAppLanguage), appText("Connecting securely to your account…", activeAppLanguage))
                    account == null -> ErrorPanel(appText("Couldn’t load your account", activeAppLanguage), loadError ?: appText("Check your connection and try again.", activeAppLanguage), refresh)
                    account.isUnauthorized -> NativeAuthPanel(api, refresh)
                    !account.isSuccess -> ErrorPanel(appText("Account unavailable", activeAppLanguage), localizedApiError(account, activeAppLanguage), refresh)
                    account.usernameRequired -> UsernameSetupPanel(api, refresh)
                    chats == null && loading -> LoadingPanel(appText("Loading conversations", activeAppLanguage), appText("Your account is connected. Getting your chats…", activeAppLanguage))
                    chats == null -> ErrorPanel(appText("Chats aren’t ready", activeAppLanguage), loadError ?: appText("We couldn’t retrieve your conversations.", activeAppLanguage), refresh)
                    !chats.isSuccess -> ErrorPanel(appText("Chats unavailable", activeAppLanguage), localizedApiError(chats, activeAppLanguage), refresh)
                    else -> ConversationList(chats, api, openConversation, onNewChat, showArchivedChats) { showArchivedChats = it }
                }
            }
            Destination.Discover -> DiscoveryMapPanel(api = api, onOpenEvents = { navigate(Destination.Events) })
            Destination.Events -> EventsPanel(api)
            Destination.Groups -> ChannelsPanel(api, {})
            Destination.Calls -> when {
                account == null && loading -> LoadingPanel(appText("Loading conversations", activeAppLanguage), appText("Your account is connected. Getting your chats…", activeAppLanguage))
                account == null -> ErrorPanel(appText("Couldn’t load your account", activeAppLanguage), loadError ?: appText("Check your connection and try again.", activeAppLanguage), refresh)
                account.isUnauthorized -> NativeAuthPanel(api, refresh)
                !account.isSuccess -> ErrorPanel(appText("Account unavailable", activeAppLanguage), localizedApiError(account, activeAppLanguage), refresh)