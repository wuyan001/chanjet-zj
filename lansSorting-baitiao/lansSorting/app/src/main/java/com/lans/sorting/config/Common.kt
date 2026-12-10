package com.lans.sorting.config

import java.math.RoundingMode
import java.text.DecimalFormat


const val ERRORCODE_SORTED = 5001
var default_print_text_size = 32f


const val KEY_USERBEAN = "userinfo"
const val KEY_BASEURL_TYPE = "key_baseurl_type" //1:企业自建应用   2:应用商店应用
const val KEY_AICODE = ""
const val KEY_CONNECTED_NAME = "blueaddress"
const val baseUrl_enterprise = "https://www.lansdata.site:5001"//企业应用
const val baseUrl_self = "https://sort.lansdata.online:5001" //自建应用----白条是单独的应用--不是同一个
var baseUrl_test = "http://192.168.0.101:5001" //测试应用


// var current_base_url = baseUrl_self
// var current_base_url = baseUrl_enterprise
 var current_base_url = baseUrl_self
const val KEY_OPENCAMERA = "keyopencamera" //是否开启相机
const val KEY_TAKEPHOTO = "keytakephoto" //是否拍照
const val KEY_IDENTIFYWEIGHT = "keyidentifyweight" //自动识别称重


const val KEY_WEIGHTOPENCHECKOFFSET = "key_weightopencheckoffset" //开启数据校验
const val KEY_WEIGHTCHECKOFFSETVALUE = "keyweightcheckoffsetvaue" //偏差校验值(百分数)
const val KEY_ORDERAUTOUPLOAD = "key_orderautoupload" //订单是否自动上传
const val KEY_SMQGLOBAL = "key_smqglobal" //扫码枪全局搜索
const val KEY_WEIGHTSHOWNUM = "key_weightshownum" //软件上显示的重量值小数位
const val KEY_WEIGHTMODE = "key_weightmode" //称重取整后规则---直接抹零,四舍五入
const val KEY_ORDERREQUESTDATEDEFAULT = "key_orderrequestdatedefault" //系统中默认请求单据的日期
const val KEY_PRINTERMODE = "key_printermode" //打印机选项
const val KEY_PRINTERLEIJIMODE = "key_printerleijimode" //累计打印
const val KEY_PRICEUPDATE = "key_priceupdate" //是否允许价格修改


const val KEY_PRINTLABEL_JSON = "key_printlabel_json" //标签的 json-key


//基本设置
var settingvalue_open_camera = false //是否开启相机
var settingvalue_takephoto = false //是否拍照
var settingvalue_open_checkweightoffset = false //是否开启数据校验
var settingvalue_weight_offset = "0" //百分数
var settingvalue_order_autoupload = true //单据是否自动上传
var settingvalue_smq_global = false //扫码枪全局搜索
var settingvalue_price_update = true //允许价格修改

var isConnected_printer = false //打印机是否连接着


var settingvalue_weight_shownum = 2 //软件上要显示的称重的小数位
    set(value) {
        field = value
        when (value) {
            0 -> format_wieght_numshow = DecimalFormat("0").apply {
                if (settingvalue_weight_mode == 1) {
                    roundingMode = RoundingMode.DOWN
                } else if (settingvalue_weight_mode == 2) {
                    roundingMode = RoundingMode.HALF_DOWN
                }
            }

            1 -> format_wieght_numshow = DecimalFormat("0.0").apply {
                if (settingvalue_weight_mode == 1) {
                    roundingMode = RoundingMode.DOWN
                } else if (settingvalue_weight_mode == 2) {
                    roundingMode = RoundingMode.HALF_DOWN
                }
            }

            2 -> format_wieght_numshow = DecimalFormat("0.00").apply {
                if (settingvalue_weight_mode == 1) {
                    roundingMode = RoundingMode.DOWN
                } else if (settingvalue_weight_mode == 2) {
                    roundingMode = RoundingMode.HALF_DOWN
                }
            }

            3 -> format_wieght_numshow = DecimalFormat("0.000").apply {
                if (settingvalue_weight_mode == 1) {
                    roundingMode = RoundingMode.DOWN
                } else if (settingvalue_weight_mode == 2) {
                    roundingMode = RoundingMode.HALF_DOWN
                }
            }
        }
    }




var settingvalue_printer_model = 0 //0:无打印机  1:快麦   2:汉印


var settingvalue_printer_leiji_model = LeijiPrintModel.danci //0:统一打印  1:单次打印





var settingvalue_weight_mode = 1 //称重取整后规则---直接抹零,四舍五入---默认是直接抹零
    set(value) {
        field = value
        when (value) {
            //设置两位小数---这个模式针对的是第三位小数的取舍关系
            //要两位小数：电子秤--2.99------那么不管设置哪种模式---结果都是2.99
            //要两位小数：电子秤--2.999-----抹零：2.99；四舍五入：3.00
            1 -> format_wieght_numshow.roundingMode = RoundingMode.DOWN   //直接抹零
            2 -> format_wieght_numshow.roundingMode = RoundingMode.HALF_DOWN //四舍五入---5直接省去
        }
        //4.6会变成4.59---不使用这个,有一个四舍五入的算法
//        format_wieght_numshow.roundingMode = RoundingMode.DOWN
    }

var settingvalue_orderdate_default = 2 //默认请求单据的时间---今天----默认是所有未完成的

//var settingvalue_weight_fromat = "%.2f" //软件上要显示的称重的小数位
var format_wieght_numshow = DecimalFormat("#.00").apply {
    roundingMode = RoundingMode.DOWN
} //软件上要显示的称重的小数位

var filename_backup_txt = "logs.txt"







