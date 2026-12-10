#代码混淆的压缩比例，值在0-7之间
-optimizationpasses 5
#包明不混合大小写
-dontusemixedcaseclassnames
#指定不去忽略非公共的库的类
-dontskipnonpubliclibraryclasses
#指定不去忽略非公共的库的类的成员
-dontskipnonpubliclibraryclassmembers
#不做预校验的操作
-dontpreverify
#生成原类名和混淆后的类名的映射文件
-verbose
-printmapping proguardMapping.txt
#指定混淆是采用的算法
-optimizations !code/simplification/cast,!field/*,!class/merging/*
#不混淆注释和内部类
-keepattributes *Annotation*,InnerClasses
#在配置规则文件中加入：---内部类不混淆--
#-keepattributes Exceptions,InnerClasses,Signature,Deprecated,SourceFile,LineNumberTable,*Annotation*,EnclosingMethod

#不混淆泛型
-keepattributes Signature
#抛出异常时保留代码行号
-keepattributes SourceFile,LineNumberTable
#忽略警告
-ignorewarnings
#要混淆jar包,必须加上这个,因为默认会把没有调用的代码排除掉
-dontshrink
 #不混淆资源类
 -keep class **.R$* {*;}
#避免混淆泛型 如果混淆报错建议关掉
-keepattributes Signature
#保留support下的所有类及其内部类
#-keep class android.support.** {*;}
#枚举不混淆
-keepclassmembers enum * {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}
#本地方法不混淆
-keepclasseswithmembernames class * {
    native <methods>;
}





#-keep class com.ble.mylibrary.common.BleConfig{
#    public static <methods>;
#    public <methods>;
#}

#-keep class com.ble.mylibrary.exception.**{*;}
-keep class com.ble.mylibrary.interfaces.**{*;}
-keep class com.ble.mylibrary.entity.**{*;}
-keep  class com.ble.mylibrary.outdevice.LScaleHelper {
    public <methods>;
    public <fields>;
 }
-keep class com.ble.mylibrary.LansManager{
        public static ** getInstance();
        public ** setBleAutoConnect(***);
        public ** setBleDisAutoConnect(***);
        public ** init(***);
}
#-keep  class com.ble.mylibrary.interfaces.WeightUpdateCallback { * ; }
#-keep  class com.ble.mylibrary.interfaces.BatteryStatusCallback { * ; }
#-keep  class com.ble.mylibrary.interfaces.WeightMode { * ; }
#-keep  class com.ble.mylibrary.interfaces.PeelMode { * ; }

#对于串口jni的混淆
-keep class android_serialport_api.**{*;}
# 保留所有包含 native 方法的类（通用规则）---省略也可以,因为native方法本身就在上述文件夹里的类中--文件整体都没混淆,所以这里不混淆也可以
-keepclasseswithmembers class * {
    native <methods>;
}

# ch34usb的jar报不混淆
-keep class cn.wch.uartlib.**{*;}

#-keep  class com.ble.mylibrary.usb.entity.UsbEntity { * ; }



#-keep class com.ble.mylibrary.outdevice.SwitchUtils{
#      public static <methods>;
#}
#-keep class com.ble.mylibrary.outdevice.BleManager{
#      public static <methods>;
#}

#-keep class com.ble.mylibrary.outdevice.BleManager{*;}
#-keep class com.ble.mylibrary.manager.VisBle{
#    public static <methods>;
#    public ** getConnectDevice();
#    public boolean isConnected(***);
#}
#-keep class com.ble.mylibrary.callback.ScanCallbackImpl











