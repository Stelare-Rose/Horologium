use jni::{JNIEnv, objects::JClass};

use crate::{with_state, wrapper::run_jni};

fn compile_tags_inner() -> anyhow::Result<()> {
    with_state(|compile| compile.compile_tags())
}

#[unsafe(no_mangle)]
pub extern "system" fn Java_cc_starrytea_horologium_Native_compileTags<'l>(
    mut env: JNIEnv<'l>,
    _class: JClass<'l>,
) {
    run_jni(&mut env, "compile tags", |_| compile_tags_inner())
}
