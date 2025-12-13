package com.jieun.currency.ui.dialog

import android.app.Dialog
import android.content.Context
import android.os.Bundle
import android.view.animation.AnimationUtils
import androidx.constraintlayout.widget.ConstraintSet
import com.jieun.currency.R
import com.jieun.currency.databinding.ErrorDialogBinding

public class ErrorDialog(context: Context) : Dialog(context) {
    //커스텀 다이얼로그 참고 자료 : https://hanyeop.tistory.com/422
    private lateinit var binding: ErrorDialogBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ErrorDialogBinding.inflate(layoutInflater)
        setContentView(binding.errorDialog)

        window?.setBackgroundDrawableResource(android.R.color.transparent)

        //애니메이션 참고 자료 : https://vvh-avv.tistory.com/133
        binding.errorDialog.startAnimation(AnimationUtils.loadAnimation(context, R.anim.shake))
    }
}