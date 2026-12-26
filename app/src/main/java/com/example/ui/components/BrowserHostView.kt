package com.example.ui.components

import android.view.ViewGroup
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import org.mozilla.geckoview.GeckoSession
import org.mozilla.geckoview.GeckoView

@Composable
fun BrowserHostView(
  session: GeckoSession?,
  onViewAttached: (GeckoView) -> Unit = {},
  onViewDetached: (GeckoView) -> Unit = {},
  useTextureView: Boolean = false,
  coverColor: Int = android.graphics.Color.TRANSPARENT,
  modifier: Modifier = Modifier,
) {
  AndroidView(
    modifier = modifier,
    factory = { context ->
      GeckoView(context).apply {
        layoutParams = ViewGroup.LayoutParams(
          ViewGroup.LayoutParams.MATCH_PARENT,
          ViewGroup.LayoutParams.MATCH_PARENT,
        )
        if (useTextureView) {
          setViewBackend(GeckoView.BACKEND_TEXTURE_VIEW)
          setDynamicToolbarMaxHeight(0)
        }
        coverUntilFirstPaint(coverColor)
        onViewAttached(this)
      }
    },
    update = { geckoView ->
      onViewAttached(geckoView)
      if (session != null && geckoView.session !== session) {
        if (geckoView.session != null) {
          geckoView.releaseSession()
        }
        geckoView.setSession(session)
        if (useTextureView) {
          geckoView.post {
            geckoView.requestLayout()
            geckoView.invalidate()
          }
        }
      } else if (session == null && geckoView.session != null) {
        geckoView.releaseSession()
      } else if (useTextureView) {
        geckoView.post {
          geckoView.requestLayout()
        }
      }
    },
    onRelease = { geckoView ->
      onViewDetached(geckoView)
      geckoView.releaseSession()
    },
  )
}
