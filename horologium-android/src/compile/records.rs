use jni::{JNIEnv, objects::JClass};

use crate::{with_state, wrapper::run_jni};

fn compile_all_records_inner() -> anyhow::Result<()> {
    with_state(|compile| compile.compile_all_records())
}

#[unsafe(no_mangle)]
pub extern "system" fn Java_cc_starrytea_horologium_Native_compileAllRecords<'l>(
    mut env: JNIEnv<'l>,
    _class: JClass<'l>,
) {
    run_jni(&mut env, "compile all records", |_| {
        compile_all_records_inner()
    })
}
