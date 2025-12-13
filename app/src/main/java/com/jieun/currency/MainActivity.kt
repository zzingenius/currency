package com.jieun.currency

import android.content.Context
import android.os.Bundle
import android.util.Log
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Spinner
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.jieun.currency.data.CurrencyTask
import com.jieun.currency.databinding.ActivityMainBinding
import com.jieun.currency.ui.dialog.ErrorDialog
import java.text.DecimalFormat
import java.text.SimpleDateFormat
import java.util.Locale


class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private val currencyTask = CurrencyTask()
    private val API_KEY: String = "-"
    private lateinit var country: String  //수취국가
    private var timestamp: Long = 0
    private var exchange_rate: Double = 0.0
    private var input: Double = 0.0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)

        setContentView(binding.root)

        //스피너 사용법 참고 : https://black-jin0427.tistory.com/222
        val spinner = findViewById<Spinner>(R.id.spinner)
        val items = resources.getStringArray(R.array.items)
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, items)

        spinner.adapter = adapter
        spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                when(position){
                    0 -> country = "KRW"
                    1 -> country = "JPY"
                    2 -> country = "PHP"
                }
                fetchData()
                binding.tvResult.visibility = View.INVISIBLE
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        //완료 버튼 클릭 시 api와 통신하여 값 받아옴 + 환율 정보 표시
        binding.button.setOnClickListener {
            input = binding.edit.text.toString().toDoubleOrNull() ?:0.0
            checkInput(input)
            hideKeyboard()
        }

        //백그라운드 클릭 시 키보드 다운 및 도움말 닫기
        binding.main.setOnClickListener {
            hideKeyboard()
            binding.tvHelp.visibility = View.INVISIBLE
        }

        //키보드의 완료 버튼 클릭 시 binding.button 액션
        binding.edit.setOnEditorActionListener(getEditorActionListener(binding.button))

        binding.ivHelp.setOnClickListener {
            binding.tvHelp.visibility = View.VISIBLE
        }

    }
    private fun fetchData(){
        currencyTask.getLiveRates(API_KEY){ response ->
            runOnUiThread {
                if(response != null){
                    Log.d("응답", response.success.toString())
                    if(response.error!=null)
                        Log.e("에러", response.error?.get("code").toString())
                    timestamp = response.timestamp
                    val time = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(timestamp * 1000)
                    binding.tvDate.text = "조회시간 : $time"

                    exchange_rate = response.quotes["USD$country"] ?: 0.0
                    val rateFormat = DecimalFormat("#,##0.00").format(exchange_rate)
                    binding.tvGetExchange.text = "$rateFormat $country/USD"


                }
            }
        }
    }
    private fun hideKeyboard() {
    // 참고 자료 : https://yuuj.tistory.com/20#google_vignette
        val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        imm.hideSoftInputFromWindow(binding.edit.windowToken, 0)
    }
    fun getEditorActionListener(view: View): TextView.OnEditorActionListener {
    //참고자료 : https://stickode.tistory.com/244
        return TextView.OnEditorActionListener { textView, actionId, keyEvent ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                view.callOnClick()
            }
            false
        }
    }

    private fun checkInput(input: Double){
        if(input <= 0.0 || input >10000.0){
            showDialog()
            binding.edit.text = null
            binding.tvResult.visibility = View.INVISIBLE
        }else{
            binding.tvResult.visibility = View.VISIBLE
            val result = DecimalFormat("#,##0.00").format(exchange_rate * input)
            binding.tvResult.text = "수취 금액은 $result $country 입니다"
        }
    }

    private fun showDialog(){
        val dialog = ErrorDialog(this)
        dialog.show()
    }





}