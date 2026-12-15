package com.shadowspark.morontomornica.domain

import android.util.Log
import com.shadowspark.morontomornica.BuildConfig

/**
 * Logging that cannot leak what the user listens to. Messages passed in must be static text or
 * numbers (never titles, file names or URIs). Release builds log nothing at debug level, and
 * warnings carry only the exception class name: exception messages and stack traces can contain
 * file names and content URIs, so they are written in debug builds only.
 */
internal object MornicaLog {
  fun d(tag: String, message: String) {
    if (BuildConfig.DEBUG) Log.d(tag, message)
  }

  fun w(tag: String, message: String, error: Throwable? = null) {
    if (BuildConfig.DEBUG) {
      Log.w(tag, message, error)
    } else {
      Log.w(tag, message + describe(error))
    }
  }

  /** Exception class only, e.g. " (SecurityException)". Never the message. */
  fun describe(error: Throwable?): String = if (error == null) "" else " (" + error.javaClass.simpleName + ")"
}
