use tao::{
    event::{Event, WindowEvent},
    event_loop::{ControlFlow, EventLoopBuilder},
    platform::android::EventLoopBuilderExtAndroid,
    window::WindowBuilder,
};
use wry::WebViewBuilder;

// ฝังโค้ด 0B และหน้าตา VS Code ลงใน Binary โดยตรง
const _SOURCE_0B: &str = include_str!("main.0b");
const VSCODE_UI: &str = include_str!("../ui/index.html");

#[no_mangle]
fn android_main(app: tao::platform::android::activity::AndroidApp) {
    let event_loop = EventLoopBuilder::new().with_android_app(app).build();
    let window = WindowBuilder::new().with_title("0B Studio").build(&event_loop).unwrap();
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
