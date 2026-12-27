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


#[no_mangle]
pub extern "system" fn Java_com_zerob_studio_MainActivity_runZeroBCode<'local>(
    mut env: jni::JNIEnv<'local>,
    _class: jni::objects::JClass<'local>,
    code: jni::objects::JString<'local>,
) -> jni::objects::JString<'local> {
    let input: String = env.get_string(&code).map(|s| s.into()).unwrap_or_default();
    let start = std::time::Instant::now();
    let mut out = String::new();
    let mut vars: std::collections::HashMap<String, String> = std::collections::HashMap::new();

    for (idx, raw) in input.lines().enumerate() {
        let line = raw.split('#').next().unwrap_or("").trim();
        if line.is_empty() { continue; }
        if let Some(rest) = line.strip_prefix("print(").and_then(|s| s.strip_suffix(')')) {
            let val = rest.trim().trim_matches('"');
            if let Some(v) = vars.get(val) {
                out.push_str(&format!("{}\n", v));
            } else {
                out.push_str(&format!("{}\n", val));
            }
        } else if let Some((lhs, rhs)) = line.split_once('=') {
            if !lhs.contains('!') && !lhs.contains('<') && !lhs.contains('>') {
                let k = lhs.trim().strip_prefix("mut ").unwrap_or(lhs.trim()).split(':').next().unwrap_or("").trim();
                let v = rhs.trim().trim_matches('"');
                if !k.is_empty() {
                    vars.insert(k.to_string(), v.to_string());
                }
            }
        } else if line.ends_with(':') && !line.starts_with("def ") && !line.starts_with("if ") && !line.starts_with("for ") && !line.starts_with("vec ") && !line.starts_with("while ") && !line.starts_with("struct ") && !line.starts_with("soa ") && !line.starts_with("impl ") && !line.starts_with("tick ") && !line.starts_with("else") && !line.starts_with("elif ") {
            out.push_str(&format!("[Line {}] Unknown block header: {}\n", idx + 1, line));
        }
    }

    let elapsed = start.elapsed().as_micros();
    out.push_str(&format!("[0B Engine] Finished in {} us", elapsed));
    env.new_string(out).expect("Couldn't create java string!").into_raw().into()
}
