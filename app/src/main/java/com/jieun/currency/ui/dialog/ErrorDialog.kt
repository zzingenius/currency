package com.jieun.currency.ui.dialog

import android.app.Dialog
import android.content.Context
import android.os.Bundle
import android.view.animation.AnimationUtils
import androidx.constraintlayout.widget.ConstraintSet
import com.jieun.currency.R
import com.jieun.currency.databinding.ErrorDialogBinding

public class ErrorDialog(context: Context, private val code: Double) : Dialog(context) {
    //커스텀 다이얼로그 참고 자료 : https://hanyeop.tistory.com/422
    private lateinit var binding: ErrorDialogBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ErrorDialogBinding.inflate(layoutInflater)
        setContentView(binding.errorDialog)

        window?.setBackgroundDrawableResource(android.R.color.transparent)

        //애니메이션 참고 자료 : https://vvh-avv.tistory.com/133
        binding.errorDialog.startAnimation(AnimationUtils.loadAnimation(context, R.anim.shake))

        setErrorText(code)
    }
    private fun setErrorText(code: Double){
        when(code){
            0.0 -> binding.toastError.text = "송금액이 올바르지 않습니다."
            1.0 -> binding.toastError.text = "네트워크를 확인해주세요."
            else -> binding.toastError.text = "환율 정보를 불러올 수 없습니다. \n오류 : $code"
        }

    }
}