use tao::{
    event::{Event, WindowEvent},
    event_loop::{ControlFlow, EventLoopBuilder},
    platform::android::EventLoopBuilderExtAndroid,
    window::WindowBuilder,
};
use wry::WebViewBuilder;

// ดึงผลลัพธ์จากการ Compile ไฟล์ src/main.0b เข้ามาใช้งาน
include!(concat!(env!("OUT_DIR"), "/generated_0b.rs"));

const VSCODE_UI: &str = include_str!("../ui/index.html");

#[no_mangle]
fn android_main(app: tao::platform::android::activity::AndroidApp) {
    let app_title = boot_studio(); // เรียกฟังก์ชันที่เขียนใน main.0b
    let event_loop = EventLoopBuilder::new().with_android_app(app).build();
    let window = WindowBuilder::new().with_title(app_title).build(&event_loop).unwrap();
    let _webview = WebViewBuilder::new()
        .with_html(VSCODE_UI)
        .build(&window)
        .unwrap();

    event_loop.run(move |event, _, control_flow| {
        *control_flow = ControlFlow::Wait;
        if let Event::WindowEvent { event: WindowEvent::CloseRequested, .. } = event {
            *control_flow = ControlFlow::Exit;
        }
    });
}
