package com.gomdev.gles

interface GLESAnimatorCallback {
    fun onAnimation(current: GLESVector3)

    fun onCancel()

    fun onFinished()
}
