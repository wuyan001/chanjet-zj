package com.lans.sorting.views

import android.app.Activity
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.text.Editable
import android.text.TextWatcher
import android.view.Gravity
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.PopupWindow
import com.lans.sorting.databinding.LayoutPopSearchEnvBinding
import com.lans.sorting.utils.DensityUtils
import com.lans.sorting.views.pickview.EasyPickerView
import com.lans.sorting.views.pickview.PickEntity

class PopSearchEnv(private val ctx: Context, val builder: Builder) : PopupWindow() {
    val binding = LayoutPopSearchEnvBinding.inflate(LayoutInflater.from(ctx))
    private val width_screen = DensityUtils.getScreenSize(true)
    private val height_screen = DensityUtils.getScreenSize(false)

    init {
        contentView = binding.root
        isOutsideTouchable = true
        isTouchable = true
        isFocusable = true
        width = (width_screen * 0.6).toInt()
        height = (height_screen * 0.6).toInt()
//        height = ViewGroup.LayoutParams.WRAP_CONTENT
        setBackgroundDrawable(ColorDrawable(Color.WHITE))
        initView()
    }

    private fun initView() {
//        val suppliers = builder.list_suppliers ?: arrayListOf(
//            PickEntity("广州市处广广告有限公司"),
//            PickEntity("广州市正源供应链管理有限公司"),
//            PickEntity("广州市海珠区清明酒店用品商行"),
//            PickEntity("广东美滋农产品有限公司"),
//            PickEntity("广东益德食品有限公司")
//        )

        binding.tvTitle.text = builder.title
        val list_data = builder.list_data
        binding.epv.setDataList(list_data)
        binding.epv.moveTo(0)
        binding.tvSelectedCurr.text = list_data[0].name.toString()
        binding.epv.setOnScrollChangedListener(object :
            EasyPickerView.OnScrollChangedListener {
            override fun onScrollChanged(curIndex: Int) {
                // 滑动过程中当前项

            }

            override fun onScrollFinished(curIndex: Int) {
                // 滑动结束后最终选中项
                if (curIndex != -1 && list_data.isNotEmpty()) {
                    val currSupplier = list_data[curIndex]
                    binding.tvSelectedCurr.text = currSupplier.name
                }
            }
        })

        binding.etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                binding.epv.searchTo(s.toString())
            }
        })

        binding.btnCancel.setOnClickListener { dismiss() }
        binding.btnConfirm.setOnClickListener {
//            val index = binding.epv.getCurIndex()
//            builder.listenter_click!!.invoke(index)
          val select_text =   binding.tvSelectedCurr.text.toString()
            builder.listenter_click!!.invoke(select_text)
            dismiss()
        }
    }

    fun show_center(activity: Activity) {
        if (this.isShowing) {
            dismiss()
        }
        showAtLocation(activity.window.decorView, Gravity.CENTER, 0, 0)
        update()
    }

    class Builder(val context: Context) {
        var listenter_click: ((String) -> Unit)? = null
        var list_data: ArrayList<PickEntity> = arrayListOf()
        var title: String = ""
        fun setListenter(listenter: (String) -> Unit): Builder {
            this.listenter_click = listenter
            return this
        }
        fun setTitle(title:String): Builder {
            this.title = title
            return this
        }

        fun setData(list_data: MutableList<String>): Builder {
           list_data.forEach{
               this.list_data.add(PickEntity(it))
           }
            return this
        }

        fun build(): PopSearchEnv {
            return PopSearchEnv(context, this)
        }
    }
}
