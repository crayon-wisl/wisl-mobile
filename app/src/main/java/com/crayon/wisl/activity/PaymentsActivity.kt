package com.crayon.wisl.activity

import android.os.Bundle
import android.util.Log
import android.webkit.WebView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.crayon.wisl.BuildConfig
import com.crayon.wisl.databinding.ActivityPaymentsBinding
import com.crayon.wisl.repository.NetworkResult
import com.crayon.wisl.repository.PaymentRepository
import com.tosspayments.paymentsdk.PaymentWidget
import com.tosspayments.paymentsdk.model.PaymentCallback
import com.tosspayments.paymentsdk.model.PaymentWidgetStatusListener
import com.tosspayments.paymentsdk.model.TossPaymentResult
import com.tosspayments.paymentsdk.view.PaymentMethod
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class PaymentsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPaymentsBinding
    private var paymentWidget: PaymentWidget? = null

    @Inject
    lateinit var paymentRepository: PaymentRepository

    // 결제 정보를 저장할 변수들
    private var articleId: Int = 0
    private var articleTitle: String = ""
    private var orderNum: String = ""
    private var amount: Int = 0
    private var isPointCharge: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (BuildConfig.DEBUG) {
            WebView.setWebContentsDebuggingEnabled(true)
        }

        binding = ActivityPaymentsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        receiveIntentData()
        setupActionBar()

        if (validateTossPaymentsKey()) {
            // PaymentWidget은 Activity가 STARTED 되기 전에 반드시 생성해야 함
            initPaymentWidget()

            // 포인트 충전인 경우 먼저 결제 준비 API 호출 후 렌더링
            if (isPointCharge) {
                preparePayment()
            } else {
                // 일반 결제는 바로 렌더링
                setupPaymentWidget()
            }
        } else {
            showKeyErrorAndFinish()
        }
    }

    private fun receiveIntentData() {
        articleId = intent.getIntExtra("articleId", 0)
        articleTitle = intent.getStringExtra("articleTitle") ?: ""
        orderNum = intent.getStringExtra("orderNum") ?: ""
        amount = intent.getIntExtra("amount", 0)

        // 포인트 충전 여부 확인
        isPointCharge = articleTitle.contains("포인트 충전") || articleId == -1

        Log.d("PaymentsActivity", "받은 데이터 - articleId: $articleId, title: $articleTitle")
        Log.d("PaymentsActivity", "결제 정보 - orderNum: $orderNum, amount: $amount")
        Log.d("PaymentsActivity", "포인트 충전 여부: $isPointCharge")

        // 유효성 검사
        if (orderNum.isEmpty() || amount <= 0) {
            Log.w("PaymentsActivity", "유효하지 않은 결제 정보")
            Toast.makeText(this, "잘못된 결제 정보입니다.", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        // 포인트 충전이 아닌데 articleId가 0이면 에러
        if (!isPointCharge && articleId == 0) {
            Log.w("PaymentsActivity", "유효하지 않은 게시글 ID")
            Toast.makeText(this, "잘못된 결제 정보입니다.", Toast.LENGTH_SHORT).show()
            finish()
            return
        }
    }

    private fun preparePayment() {
        lifecycleScope.launch {
            try {
                Log.d("PaymentsActivity", "결제 준비 API 호출 시작")

                binding.payButton.isEnabled = false
                binding.payButton.text = "결제 준비 중..."

                when (val result = paymentRepository.preparePayment(
                    amount = amount,
                    orderName = articleTitle
                )) {
                    is NetworkResult.Success -> {
                        val response = result.data
                        orderNum = response.orderId // 서버에서 받은 orderId로 업데이트

                        Log.d("PaymentsActivity", "결제 준비 성공 - orderId: $orderNum")

                        runOnUiThread {
                            // PaymentWidget은 이미 onCreate에서 생성됨, 렌더링만 진행
                            setupPaymentWidget()
                        }
                    }
                    is NetworkResult.Error -> {
                        Log.e("PaymentsActivity", "결제 준비 실패: ${result.message}")

                        runOnUiThread {
                            Toast.makeText(
                                this@PaymentsActivity,
                                "결제 준비에 실패했습니다: ${result.message}",
                                Toast.LENGTH_LONG
                            ).show()
                            finish()
                        }
                    }
                    is NetworkResult.Loading -> {
                        // 로딩 상태는 이미 처리됨
                    }
                }
            } catch (e: Exception) {
                Log.e("PaymentsActivity", "결제 준비 중 예외 발생", e)

                runOnUiThread {
                    Toast.makeText(
                        this@PaymentsActivity,
                        "결제 준비 중 오류가 발생했습니다: ${e.message}",
                        Toast.LENGTH_LONG
                    ).show()
                    finish()
                }
            }
        }
    }

    private fun setupActionBar() {
        supportActionBar?.hide()

        val toolbar = binding.toolbar
        val backButton = binding.btnBack
        val toolbarTitle = binding.toolbarTitle

        backButton.setOnClickListener {
            onBackPressed()
        }

        toolbarTitle.text = if (isPointCharge) "포인트 충전" else "결제하기"
    }

    private fun validateTossPaymentsKey(): Boolean {
        val clientKey = getTossPaymentsClientKey()
        return clientKey.isNotEmpty() && (clientKey.startsWith("test_gck_") || clientKey.startsWith("live_gck_"))
    }

    private fun getTossPaymentsClientKey(): String {
        return "test_gck_docs_Ovk5rk1EwkEbP0W43n07xlzm"
//        return "test_ck_Z1aOwX7K8mXaZokMv0D9ryQxzvNP"
    }

    private fun showKeyErrorAndFinish() {
        Toast.makeText(
            this,
            "결제 시스템 설정 오류입니다.\n개발자에게 문의해주세요.",
            Toast.LENGTH_LONG
        ).show()
        finish()
    }

    private fun initPaymentWidget() {
        try {
            val clientKey = getTossPaymentsClientKey()
            val customerKey = generateCustomerKey()

            Log.d("PaymentsActivity", "PaymentWidget 초기화")
            Log.d("PaymentsActivity", "clientKey: ${clientKey.take(20)}...")
            Log.d("PaymentsActivity", "customerKey: $customerKey")

            paymentWidget = PaymentWidget(
                activity = this@PaymentsActivity,
                clientKey = clientKey,
                customerKey = customerKey
            )

            Log.d("PaymentsActivity", "PaymentWidget 생성 완료")

        } catch (e: Exception) {
            Log.e("PaymentsActivity", "PaymentWidget 초기화 실패", e)
            Toast.makeText(this, "결제 시스템 초기화에 실패했습니다.", Toast.LENGTH_LONG).show()
            finish()
        }
    }

    private fun generateCustomerKey(): String {
        return if (isPointCharge) {
            "customer_point_${System.currentTimeMillis()}"
        } else {
            "customer_article_${articleId}_${System.currentTimeMillis()}"
        }
    }

    private fun setupPaymentWidget() {
        paymentWidget?.let { widget ->

            val paymentWidgetStatusListener = object : PaymentWidgetStatusListener {
                override fun onFail(fail: TossPaymentResult.Fail) {
                    Log.d("PaymentWidgetStatusListener", "결제위젯 렌더링 실패 : ${fail.errorMessage}")
                }

                override fun onLoad() {
                    Log.d("PaymentWidgetStatusListener", "결제위젯 렌더링 완료")
                    runOnUiThread {
                        binding.payButton.isEnabled = true
                        binding.payButton.text = "결제하기"
                    }
                }
            }

            try {
                widget.renderPaymentMethods(
                    method = binding.paymentWidget,
                    amount = PaymentMethod.Rendering.Amount(amount),
                    paymentWidgetStatusListener = paymentWidgetStatusListener
                )

                widget.renderAgreement(binding.agreementWidget)

                Log.d("PaymentsActivity", "PaymentWidget 렌더링 시작 - 금액: $amount")

            } catch (e: Exception) {
                Log.e("PaymentsActivity", "PaymentWidget 렌더링 실패", e)
                Toast.makeText(this, "결제 화면 로딩에 실패했습니다.", Toast.LENGTH_LONG).show()
                finish()
            }

            binding.payButton.setOnClickListener {
                if (binding.payButton.isEnabled) {
                    requestPayment(widget, amount)
                }
            }
        }
    }

    private fun requestPayment(widget: PaymentWidget, paymentAmount: Int) {
        try {
            binding.payButton.isEnabled = false
            binding.payButton.text = "결제 진행 중..."

            val orderName = generateOrderName()

            Log.d(
                "PaymentsActivity",
                "결제 요청 - orderId: $orderNum, orderName: $orderName, amount: $paymentAmount"
            )

            widget.requestPayment(
                paymentInfo = PaymentMethod.PaymentInfo(
                    orderId = orderNum,
                    orderName = orderName
                ),
                paymentCallback = object : PaymentCallback {
                    override fun onPaymentSuccess(success: TossPaymentResult.Success) {
                        Log.i("PaymentsActivity", "=== 결제 성공 ===")
                        Log.i("PaymentsActivity", "paymentKey: ${success.paymentKey}")
                        Log.i("PaymentsActivity", "orderId: ${success.orderId}")
                        Log.i("PaymentsActivity", "amount: ${success.amount}")

                        handlePaymentSuccess(success)
                    }

                    override fun onPaymentFailed(fail: TossPaymentResult.Fail) {
                        Log.e("PaymentsActivity", "=== 결제 실패 ===")
                        Log.e("PaymentsActivity", "errorCode: ${fail.errorCode}")
                        Log.e("PaymentsActivity", "errorMessage: ${fail.errorMessage}")

                        runOnUiThread {
                            binding.payButton.isEnabled = true
                            binding.payButton.text = "결제하기"

                            val errorMessage = when {
                                fail.errorMessage.contains("사용자가 취소") -> "결제가 취소되었습니다."
                                fail.errorMessage.contains("한도") -> "카드 한도를 확인해주세요."
                                fail.errorMessage.contains("잔액") -> "계좌 잔액을 확인해주세요."
                                else -> "결제에 실패했습니다: ${fail.errorMessage}"
                            }

                            Toast.makeText(this@PaymentsActivity, errorMessage, Toast.LENGTH_LONG)
                                .show()
                        }
                    }
                }
            )

        } catch (e: Exception) {
            Log.e("PaymentsActivity", "결제 요청 중 오류", e)
            runOnUiThread {
                binding.payButton.isEnabled = true
                binding.payButton.text = "결제하기"
                Toast.makeText(this, "결제 요청에 실패했습니다.", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun generateOrderName(): String {
        return if (isPointCharge) {
            "포인트 충전"
        } else if (articleTitle.isNotEmpty()) {
            "게시글 홍보: ${articleTitle.take(20)}${if (articleTitle.length > 20) "..." else ""}"
        } else {
            "게시글 홍보 ($articleId)"
        }
    }

    private fun handlePaymentSuccess(success: TossPaymentResult.Success) {
        val logMessage = if (isPointCharge) {
            "포인트 충전 결제 완료"
        } else {
            "게시글 ID $articleId 홍보 결제 완료"
        }

        Log.d("PaymentsActivity", logMessage)
        Log.d("PaymentsActivity", "OrderNum: $orderNum, Amount: $amount")
        Log.d("PaymentsActivity", "PaymentKey: ${success.paymentKey}")
//        Log.d("PaymentsActivity", "handlePaymentSuccess: ${success.}")

        lifecycleScope.launch {
            try {
                runOnUiThread {
                    binding.payButton.isEnabled = false
                    binding.payButton.text = "결제 확인 중..."
                }

                when (val result = paymentRepository.confirmPayment(
                    paymentKey = success.paymentKey,
                    orderId = success.orderId,
                    amount = amount
                )) {
                    is NetworkResult.Success -> {
                        Log.d("PaymentsActivity", "결제 확인 API 성공: ${result.data}")

                        runOnUiThread {
                            val successMessage = if (isPointCharge) {
                                "포인트 충전이 완료되었습니다!"
                            } else {
                                "게시글 홍보 결제가 완료되었습니다!"
                            }

                            Toast.makeText(
                                this@PaymentsActivity,
                                successMessage,
                                Toast.LENGTH_LONG
                            ).show()

                            finish()
                        }
                    }
                    is NetworkResult.Error -> {
                        Log.e("PaymentsActivity", "결제 확인 API 실패: ${result.message}")

                        runOnUiThread {
                            binding.payButton.isEnabled = true
                            binding.payButton.text = "결제하기"

                            Toast.makeText(
                                this@PaymentsActivity,
                                "결제 확인에 실패했습니다: ${result.message}",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    }
                    is NetworkResult.Loading -> {
                        // 로딩 상태는 이미 처리됨
                    }
                }

            } catch (e: Exception) {
                Log.e("PaymentsActivity", "결제 확인 중 예외 발생", e)

                runOnUiThread {
                    binding.payButton.isEnabled = true
                    binding.payButton.text = "결제하기"

                    Toast.makeText(
                        this@PaymentsActivity,
                        "결제 확인 중 오류가 발생했습니다: ${e.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }

    override fun onDestroy() {
        super.onDestroy()
        paymentWidget = null
    }
}