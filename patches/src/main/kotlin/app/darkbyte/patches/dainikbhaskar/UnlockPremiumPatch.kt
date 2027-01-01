package app.darkbyte.patches.dainikbhaskar

import app.darkbyte.patches.shared.Constants.DAINIKBHASKAR_COMPATIBILITY
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private val dismissMediaPreviewNudgeAndVideoGatePatch = patch {
    execute {
        MediaPreviewSubscriptionNudgeOnCreateFingerprint.method.addInstructions(
            0,
            """
                const-string v0, "video_subscription_continue_video"
                invoke-virtual {p0, v0}, Lcom/dainikbhaskar/features/mediapreview/ui/MediaPreviewSubscriptionNudgeFragment;->i(Ljava/lang/String;)V
                return-void
            """
        )
        try {
            VideoViewHolderShowSubscriptionFingerprint.method.addInstructions(
                0,
                """
                    return-void
                """
            )
        } catch (ignored: Throwable) {
        }
    }
}

private val hideNewsFeedAdsPatch = patch {
    execute {
        AdsViewHolderBindFingerprint.method.addInstructions(
            0,
            """
                return-void
            """
        )
    }
}

private val spoofLocalSubscriptionEntityPatch = patch {
    execute {
        SubscriptionStatusEntityConstructorFingerprint.method.addInstructions(
            0,
            """
                const-string p1, "ACTIVE"
                const-string p2, "PREMIUM"
            """
        )
    }
}

private val spoofSubsDataDtoPatch = patch {
    execute {
        SubsDataDTOConstructorFingerprint.method.addInstructions(
            0,
            """
                const-string p3, "ACTIVE"
                const-string p4, "PREMIUM"
            """
        )
    }
}

private val unlockEpaperSubPatch = patch {
    execute {
        try {
            EpaperEditionFetchConstructorFingerprint.method.addInstructions(
                0,
                """
                    const/4 p4, 0x0
                """
            )
        } catch (ignored: Throwable) {
        }
        try {
            EpaperResponseModelConstructorFingerprint.method.addInstructions(
                0,
                """
                    const/4 p1, 0x0
                    const/4 p4, 0x0
                """
            )
        } catch (ignored: Throwable) {
        }
        try {
            EpaperSubsIntroFragmentFingerprint.method.addInstructions(
                0,
                """
                    const-string v0, "subscription_expire_open_epaper"
                    invoke-virtual {p0, v0}, Lcom/dainikbhaskar/epaper/subscription/ui/EpaperSubscriptionIntroFragment;->i(Ljava/lang/String;)V
                """
            )
        } catch (ignored: Throwable) {
        }
        try {
            EpaperSubsExpireFragmentFingerprint.method.addInstructions(
                0,
                """
                    const-string v0, "subscription_expire_open_epaper"
                    invoke-virtual {p0, v0}, Lcom/dainikbhaskar/epaper/subscription/ui/EpaperSubscriptionExpireFragment;->i(Ljava/lang/String;)V
                """
            )
        } catch (ignored: Throwable) {
        }
        try {
            EpaperDetailSubsIntroFragmentFingerprint.method.addInstructions(
                0,
                """
                    const-string v0, "subscription_expire_open_epaper"
                    invoke-virtual {p0, v0}, Lcom/dainikbhaskar/epaper/epaperedition/ui/EpaperDetailSubscriptionIntroFragment;->i(Ljava/lang/String;)V
                """
            )
        } catch (ignored: Throwable) {
        }
    }
}

private val removeBlockerPromptsSubPatch = patch {
    execute {
        BlockerScreenActivityFingerprint.method.addInstructions(
            0,
            """
               invoke-virtual {p0}, Landroid/app/Activity;->finish()V
               return-void
            """
        )
    }
}

private val bypassNewsDetailLockPatch = patch {
    execute {
        NewsDetailDtoGetPromptFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return-object v0
            """
        )
        NewsDetailDtoGetArticleLockTypeFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return-object v0
            """
        )
    }
}

private val newsDetailApiVersionPatch = patch {
    execute {
        try {
            val remoteMethod = NewsDetailRemoteGetNewsDetailFingerprint.method
            val remoteInsns = remoteMethod.implementation!!.instructions

            for ((index, insn) in remoteInsns.withIndex()) {
                if (insn.opcode == Opcode.CONST_STRING && insn is OneRegisterInstruction) {
                    val ref = (insn as ReferenceInstruction).reference
                    if (ref is StringReference && (ref.string == "2.0" || ref.string == "1.0")) {
                        val reg = insn.registerA
                        remoteMethod.replaceInstruction(
                            index,
                            "invoke-static {}, Lapp/darkbyte/dainikbhaskar/DainikBhaskarExtension;->getApiVersion()Ljava/lang/String;"
                        )
                        remoteMethod.addInstructions(
                            index + 1,
                            """
                                move-result-object v$reg
                            """
                        )
                        break
                    }
                }
            }
        } catch (ignored: Throwable) {
        }
    }
}

private val injectApiToolbarButtonPatch = patch {
    execute {
        try {
            NewsDetailOnViewCreatedFingerprint.method.addInstructions(
                0,
                """
                    invoke-static {p0}, Lapp/darkbyte/dainikbhaskar/DainikBhaskarExtension;->setFragmentRef(Ljava/lang/Object;)V
                    invoke-static {p1}, Lapp/darkbyte/dainikbhaskar/DainikBhaskarExtension;->injectApiToggleButtonFromView(Ljava/lang/Object;)V
                """
            )
        } catch (ignored: Throwable) {
        }

        try {
            val setupMethod = NewsDetailSetupToolbarFingerprint.method

            val setupInsns = setupMethod.implementation!!.instructions
            val returnIndex = setupInsns.indexOfLast { it.opcode == Opcode.RETURN_VOID }
            if (returnIndex >= 0) {
                setupMethod.addInstructions(
                    returnIndex,
                    """
                        invoke-static {p0, p1}, Lapp/darkbyte/dainikbhaskar/DainikBhaskarExtension;->onToolbarReady(Ljava/lang/Object;Ljava/lang/Object;)V
                    """
                )
            }
        } catch (ignored: Throwable) {
        }

        try {
            UpdateOptionMenuShareNudgeStateFingerprint.method.addInstructions(
                0,
                """
                    invoke-static {p0}, Lapp/darkbyte/dainikbhaskar/DainikBhaskarExtension;->setFragmentRef(Ljava/lang/Object;)V
                    invoke-static {p2}, Lapp/darkbyte/dainikbhaskar/DainikBhaskarExtension;->injectApiToggleButton(Ljava/lang/Object;)V
                """
            )
        } catch (ignored: Throwable) {
        }
    }
}

private val newsDetailAutoRetryPatch = patch {
    execute {
        GetNewsDetailFetchFromNetworkFingerprint.method.addInstructions(
            0,
            """
                invoke-static {}, Lapp/darkbyte/dainikbhaskar/DainikBhaskarExtension;->onFetchStarted()V
            """
        )

        val dtoCtor = NewsDetailDtoSerializationConstructorFingerprint.method

        val ctorInsns = dtoCtor.implementation!!.instructions
        for (index in ctorInsns.indices.reversed()) {
            if (ctorInsns[index].opcode == Opcode.RETURN_VOID) {
                dtoCtor.addInstructions(
                    index,
                    """
                        invoke-static/range {p0 .. p0}, Lapp/darkbyte/dainikbhaskar/DainikBhaskarExtension;->onNewsDetailDtoParsed(Ljava/lang/Object;)V
                    """
                )
                break
            }
        }
    }
}

private val forceActivePremiumStatusUiPatch = patch {
    execute {
        SubscriptionStatusOnViewCreatedFingerprint.method.addInstructions(
            0,
            """
                invoke-static {p0}, Lapp/darkbyte/dainikbhaskar/DainikBhaskarExtension;->onSubscriptionFragmentReady(Ljava/lang/Object;)V
            """
        )

        try {
            Vg4ExecuteFingerprint.method.addInstructions(
                0,
                """
                    invoke-static {p1}, Lapp/darkbyte/dainikbhaskar/DainikBhaskarExtension;->createActiveSubscriptionFlow(Ljava/lang/Object;)Ljava/lang/Object;
                    move-result-object v0
                    if-eqz v0, :cond_orig_flow
                    check-cast v0, Lxp4;
                    return-object v0
                    :cond_orig_flow
                    nop
                """
            )
        } catch (ignored: Throwable) {
        }

        try {
            SubscriptionStatusEmitFingerprint.method.addInstructions(
                0,
                """
                    invoke-static/range {p0 .. p1}, Lapp/darkbyte/dainikbhaskar/DainikBhaskarExtension;->forceActivePremiumState(Ljava/lang/Object;Ljava/lang/Object;)Z
                    move-result v0
                    if-eqz v0, :cond_allow_emit
                    sget-object v0, Lewc;->a:Lewc;
                    return-object v0
                    :cond_allow_emit
                    nop
                """
            )
        } catch (ignored: Throwable) {
        }
    }
}

private val restrictLoginToEpaperAndProfilePatch = patch {
    execute {
        try {
            val onCreateMethod = LoginFlowControllerOnCreateFingerprint.method
            val onCreateInsns = onCreateMethod.implementation!!.instructions
            val returnIdx = onCreateInsns.indexOfLast { it.opcode == Opcode.RETURN_VOID }
            if (returnIdx >= 0) {
                onCreateMethod.addInstructions(
                    returnIdx,
                    """
                        iget-object v0, p0, Lcom/dainikbhaskar/loginprofilepreferences/ui/LoginFlowControllerFragment;->c:Lcom/dainikbhaskar/libraries/actions/data/LoginFlowControllerDeepLinkData;
                        invoke-static {v0}, Lapp/darkbyte/dainikbhaskar/DainikBhaskarExtension;->setCurrentLoginSource(Ljava/lang/Object;)V
                    """
                )
            }
        } catch (ignored: Throwable) {}

        try {
            val onViewCreatedMethod = LoginFlowControllerOnViewCreatedFingerprint.method
            val viewCreatedInsns = onViewCreatedMethod.implementation!!.instructions
            val viewCreatedReturnIdx = viewCreatedInsns.indexOfLast { it.opcode == Opcode.RETURN_VOID }
            if (viewCreatedReturnIdx >= 0) {
                onViewCreatedMethod.addInstructions(
                    viewCreatedReturnIdx,
                    """
                        invoke-static {}, Lapp/darkbyte/dainikbhaskar/DainikBhaskarExtension;->isCurrentLoginSourceAllowed()Z
                        move-result v0
                        if-nez v0, :cond_allow_flow_controller
                        invoke-static {p0}, Lapp/darkbyte/dainikbhaskar/DainikBhaskarExtension;->handleLoginFlowCancellation(Ljava/lang/Object;)V
                        :cond_allow_flow_controller
                        nop
                    """
                )
            }
        } catch (ignored: Throwable) {}
    }
}

// ─── Top-level exported patch ────────────────────────────────────────────────

@Suppress("unused")
val unlockPremiumPatch = patch(
    name = "Unlock Premium",
    description = "Unlocks e-paper access on login, unlock full news and video without login and adds manual premium switching in news feed.",
    default = true
) {
    compatibleWith(DAINIKBHASKAR_COMPATIBILITY)
    extendWith("extensions/dainikbhaskar.mpe")

    dependsOn(dismissMediaPreviewNudgeAndVideoGatePatch)
    dependsOn(hideNewsFeedAdsPatch)
    dependsOn(newsDetailAutoRetryPatch)
    dependsOn(spoofLocalSubscriptionEntityPatch)
    dependsOn(spoofSubsDataDtoPatch)
    dependsOn(unlockEpaperSubPatch)
    dependsOn(removeBlockerPromptsSubPatch)
    dependsOn(bypassNewsDetailLockPatch)
    dependsOn(newsDetailApiVersionPatch)
    dependsOn(injectApiToolbarButtonPatch)
    dependsOn(forceActivePremiumStatusUiPatch)
    dependsOn(restrictLoginToEpaperAndProfilePatch)
}
