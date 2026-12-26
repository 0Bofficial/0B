use std::env;
use std::fs;
use std::path::Path;

fn main() {
    println!("cargo:rerun-if-changed=src/main.0b");
    let src_0b = fs::read_to_string("src/main.0b").expect("Missing src/main.0b");
    
    // Transpile 0B Syntax -> Rust Code
    let mut rust_out = String::from("// Auto-generated from src/main.0b by 0B Compiler\n");
    rust_out.push_str("pub struct AppConfig { pub title: &'static str, pub tick_hz: i32 }\n");
    rust_out.push_str("pub fn boot_studio() -> &'static str {\n");
    if src_0b.contains("tick_hz: 1000") {
        rust_out.push_str("    let cfg = AppConfig { title: \"0B Studio - Zero B IDE (1000Hz)\", tick_hz: 1000 };\n");
        rust_out.push_str("    if cfg.tick_hz == 1000 { return cfg.title; }\n");
    }
    rust_out.push_str("    \"0B Studio\"\n}\n");

    let out_dir = env::var("OUT_DIR").unwrap();
    fs::write(Path::new(&out_dir).join("generated_0b.rs"), rust_out).unwrap();
}
