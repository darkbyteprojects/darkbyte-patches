package app.darkbyte.patches.dainikbhaskar

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.string


internal object BhaskarAnalyticsTrackFingerprint : Fingerprint(
    name = "e",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Ljava/util/Map;"),
    filters = listOf(string("BhaskarAnalytics failure"))
)

internal object BhaskarAnalyticsIdentifyFingerprint : Fingerprint(
    name = "d",
    returnType = "V",
    parameters = listOf("Ljava/util/Map;"),
    filters = listOf(string("BhaskarAnalytics failure"))
)

internal object NonDbTrackingFetchFingerprint : Fingerprint(
    definingClass = "Lcom/dainikbhaskar/libraries/core/apitracking/work/NonDBSampleApisTrackingWorker;",
    name = "executeWork",
    returnType = "Ljava/lang/Object;"
)

internal object FacebookSdkFullyInitializeFingerprint : Fingerprint(
    definingClass = "Lcom/facebook/FacebookSdk;",
    name = "fullyInitialize",
    returnType = "V",
    parameters = emptyList()
)

internal object FacebookSdkAutoInitFingerprint : Fingerprint(
    definingClass = "Lcom/facebook/FacebookSdk;",
    name = "setAutoInitEnabled",
    returnType = "V",
    parameters = listOf("Z")
)

internal object ComscoreAnalyticsStartFingerprint : Fingerprint(
    definingClass = "Lcom/comscore/Analytics;",
    name = "start",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;")
)

internal object OxeQueueTaskFingerprint : Fingerprint(
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        string("Tracking_Mixpanel"),
        string("Gen:Flush"),
        string("mixPanelAPI"),
        string("analytics"),
    )
)

internal object WebViewSecureFlagFingerprint : Fingerprint(
    filters = listOf(
        string("Gen:Allow Screenshot:"),
    )
)

internal object EpaperDestinationSecureFlagFingerprint : Fingerprint(
    filters = listOf(
        string("screenshotConfig"),
    )
)

// ─── Fingerprints: Subscription & E-Paper ─────────────────────────────────────

internal object SubscriptionStatusEntityConstructorFingerprint : Fingerprint(
    definingClass = "Lcom/dainikbhaskar/libraries/appcoredatabase/subscriptioncommons/SubscriptionStatusEntity;",
    name = "<init>",
    returnType = "V",
    custom = { method, _ ->
        method.parameterTypes.size == 6 && method.parameterTypes[0] == "Ljava/lang/String;"
    }
)

internal object SubsDataDTOConstructorFingerprint : Fingerprint(
    definingClass = "Lcom/dainikbhaskar/libraries/subscriptioncommons/data/remote/SubsDataDTO;",
    name = "<init>",
    returnType = "V",
    custom = { method, _ -> method.parameterTypes.size == 7 }
)

internal object EpaperSubsIntroFragmentFingerprint : Fingerprint(
    definingClass = "Lcom/dainikbhaskar/epaper/subscription/ui/EpaperSubscriptionIntroFragment;",
    name = "onViewCreated",
    returnType = "V",
    parameters = listOf("Landroid/view/View;", "Landroid/os/Bundle;")
)

internal object EpaperSubsExpireFragmentFingerprint : Fingerprint(
    definingClass = "Lcom/dainikbhaskar/epaper/subscription/ui/EpaperSubscriptionExpireFragment;",
    name = "onViewCreated",
    returnType = "V",
    parameters = listOf("Landroid/view/View;", "Landroid/os/Bundle;")
)

internal object EpaperDetailSubsIntroFragmentFingerprint : Fingerprint(
    definingClass = "Lcom/dainikbhaskar/epaper/subscription/ui/EpaperDetailSubscriptionIntroFragment;",
    name = "onViewCreated",
    returnType = "V",
    parameters = listOf("Landroid/view/View;", "Landroid/os/Bundle;")
)

internal object EpaperEditionFetchConstructorFingerprint : Fingerprint(
    name = "<init>",
    returnType = "V",
    custom = { method, _ ->
        method.parameterTypes.size == 5 &&
        method.parameterTypes[1] == "I" &&
        method.parameterTypes[2] == "Ljava/lang/String;" &&
        method.parameterTypes[3] == "Z" &&
        method.parameterTypes[4] == "I"
    }
)

internal object EpaperResponseModelConstructorFingerprint : Fingerprint(
    name = "<init>",
    returnType = "V",
    parameters = listOf("I", "Ljava/lang/String;", "Ljava/util/List;", "Z")
)

// ─── Fingerprints: Blocker Prompts & News Detail API ──────────────────────────

internal object BlockerScreenActivityFingerprint : Fingerprint(
    definingClass = "Lcom/dainikbhaskar/features/blockerscreen/ui/BlockerScreenActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;")
)

internal object NewsDetailDtoSerializationConstructorFingerprint : Fingerprint(
    definingClass = "Lcom/dainikbhaskar/features/newsfeed/detail/data/datasource/remote/NewsDetailDTO;",
    name = "<init>",
    returnType = "V",
    custom = { method, _ ->
        val params = method.parameterTypes
        params.size >= 20 && params.any { it.matches(Regex("^L[a-z][0-9][a-z];$")) }
    }
)

internal object NewsDetailDtoGetPromptFingerprint : Fingerprint(
    definingClass = "Lcom/dainikbhaskar/features/newsfeed/detail/data/datasource/remote/NewsDetailDTO;",
    name = "getPrompt",
    returnType = "Lkotlinx/serialization/json/c;",
    parameters = emptyList()
)

internal object NewsDetailDtoGetArticleLockTypeFingerprint : Fingerprint(
    definingClass = "Lcom/dainikbhaskar/features/newsfeed/detail/data/datasource/remote/NewsDetailDTO;",
    name = "getArticleLockType",
    returnType = "Ljava/lang/String;",
    parameters = emptyList()
)

internal object NewsDetailRemoteGetNewsDetailFingerprint : Fingerprint(
    definingClass = "Lcom/dainikbhaskar/features/newsfeed/detail/data/datasource/remote/NewsDetailRemoteDataSource;",
    name = "getNewsDetail",
    returnType = "Ljava/lang/Object;"
)

internal object GetNewsDetailFetchFromNetworkFingerprint : Fingerprint(
    definingClass = "Lcom/dainikbhaskar/features/newsfeed/detail/data/repository/NewsDetailRepository\$getNewsDetail\$1;",
    name = "fetchFromNetwork",
    returnType = "Ljava/lang/Object;"
)

internal object NewsDetailOnViewCreatedFingerprint : Fingerprint(
    definingClass = "Lcom/dainikbhaskar/features/newsfeed/detail/ui/NewsDetailFragment;",
    name = "onViewCreated",
    returnType = "V",
    parameters = listOf("Landroid/view/View;", "Landroid/os/Bundle;")
)

internal object NewsDetailSetupToolbarFingerprint : Fingerprint(
    definingClass = "Lcom/dainikbhaskar/features/newsfeed/detail/ui/NewsDetailFragment;",
    name = "setupToolbar",
    returnType = "V",
    custom = { method, _ ->
        method.parameterTypes.isNotEmpty() &&
            method.parameterTypes[0] == "Lcom/google/android/material/appbar/MaterialToolbar;"
    }
)

internal object UpdateOptionMenuShareNudgeStateFingerprint : Fingerprint(
    definingClass = "Lcom/dainikbhaskar/features/newsfeed/detail/ui/NewsDetailFragment;",
    name = "updateOptionMenuShareNudgeState",
    parameters = listOf(
        "Lcom/dainikbhaskar/features/newsfeed/feed/ui/models/ShareNudgeState;",
        "Lcom/google/android/material/appbar/MaterialToolbar;"
    ),
    returnType = "V"
)

internal object AdsViewHolderBindFingerprint : Fingerprint(
    definingClass = "Lcom/dainikbhaskar/features/newsfeed/feed/ui/AdsViewHolder;",
    name = "bind",
    parameters = listOf("Lcom/dainikbhaskar/libraries/newscommonmodels/feed/models/feeditems/AdsFeedItem;"),
    returnType = "V"
)

internal object MediaPreviewSubscriptionNudgeOnCreateFingerprint : Fingerprint(
    definingClass = "Lcom/dainikbhaskar/features/mediapreview/ui/MediaPreviewSubscriptionNudgeFragment;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;")
)

internal object VideoViewHolderShowSubscriptionFingerprint : Fingerprint(
    name = "q",
    returnType = "V",
    custom = { method, _ -> method.parameterTypes.size == 3 }
)

internal object SubscriptionStatusOnViewCreatedFingerprint : Fingerprint(
    definingClass = "Lcom/dainikbhaskar/features/subscription/ui/SubscriptionStatusFragment;",
    name = "onViewCreated",
    returnType = "V",
    parameters = listOf("Landroid/view/View;", "Landroid/os/Bundle;")
)

internal object SubscriptionStatusEmitFingerprint : Fingerprint(
    name = "emit",
    returnType = "Ljava/lang/Object;",
    custom = { method, _ -> method.parameterTypes.size >= 2 }
)

internal object Vg4ExecuteFingerprint : Fingerprint(
    definingClass = "Lvg4;",
    name = "execute",
    returnType = "Lxp4;",
    parameters = listOf("Ljava/lang/Object;")
)

internal object LoginFlowControllerOnCreateFingerprint : Fingerprint(
    definingClass = "Lcom/dainikbhaskar/loginprofilepreferences/ui/LoginFlowControllerFragment;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;")
)

internal object LoginFlowControllerOnViewCreatedFingerprint : Fingerprint(
    definingClass = "Lcom/dainikbhaskar/loginprofilepreferences/ui/LoginFlowControllerFragment;",
    name = "onViewCreated",
    returnType = "V",
    parameters = listOf("Landroid/view/View;", "Landroid/os/Bundle;")
)
