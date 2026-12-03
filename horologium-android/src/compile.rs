use std::path::PathBuf;

use jni::{
    JNIEnv,
    objects::{JClass, JString},
};

use crate::{with_state, wrapper::run_jni};

mod projects;
mod records;
mod tags;

fn compile_path_inner(env: &mut JNIEnv, path: &JString) -> anyhow::Result<()> {
    let path: String = env.get_string(path)?.into();
    with_state(|compile| compile.compile_path(&PathBuf::from(path)))?;
    Ok(())
}

#[unsafe(no_mangle)]
pub extern "system" fn Java_cc_starrytea_horologium_Native_compilePath<'l>(
    mut env: JNIEnv<'l>,
    _class: JClass<'l>,
    path: JString<'l>,
) {
    run_jni(&mut env, "compile path", |env| {
        compile_path_inner(env, &path)
    })
}
