use jni::JNIEnv;
use jni::objects::{JClass, JString};
use jni::sys::jstring;

// ดึงโค้ดที่ Transpile มาจาก src/main.0b
include!(concat!(env!("OUT_DIR"), "/generated_0b.rs"));

const VSCODE_UI: &str = include_str!("../ui/index.html");

#[no_mangle]
pub extern "system" fn Java_com_zerob_studio_MainActivity_getAppTitle<'local>(
    env: JNIEnv<'local>,
    _class: JClass<'local>,
) -> jstring {
    let title = boot_studio();
    env.new_string(title).unwrap().into_raw()
}

#[no_mangle]
pub extern "system" fn Java_com_zerob_studio_MainActivity_getVscodeHtml<'local>(
    env: JNIEnv<'local>,
    _class: JClass<'local>,
) -> jstring {
    env.new_string(VSCODE_UI).unwrap().into_raw()
}
