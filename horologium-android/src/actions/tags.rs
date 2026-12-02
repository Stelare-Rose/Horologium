use std::path::PathBuf;

use horologium_lib::{
    actions::Actions,
    types::{Color, Tag},
};
use jni::{
    JNIEnv,
    objects::{JClass, JString},
    sys::jstring,
};

use crate::{utils::json, wrapper::run_jni};

fn define_tag_inner(
    env: &mut JNIEnv,
    base_path: &JString,
    device_id: &JString,
    name: &JString,
    color: &JString,
) -> anyhow::Result<String> {
    let base_path: String = env.get_string(base_path)?.into();
    let device_id: String = env.get_string(device_id)?.into();
    let name: String = env.get_string(name)?.into();
    let color: Vec<Color> = json(env, color)?;

    let actions = Actions::new(PathBuf::from(base_path), device_id)?;
    let id = actions.define_tag(name, color)?;
    Ok(id.id)
}

fn modify_tag_inner(
    env: &mut JNIEnv,
    base_path: &JString,
    device_id: &JString,
    from: &JString,
    tags: &JString,
) -> anyhow::Result<String> {
    let base_path: String = env.get_string(base_path)?.into();
    let device_id: String = env.get_string(device_id)?.into();
    let from: String = env.get_string(from)?.into();
    let tags: Tag = json(env, tags)?;

    let actions = Actions::new(PathBuf::from(base_path), device_id)?;
    let id = actions.modify_tag(&PathBuf::from(from), tags)?;
    Ok(id.id)
}
#[unsafe(no_mangle)]
pub extern "system" fn Java_cc_starrytea_horologium_Native_actions_define_tag<'l>(
    mut env: JNIEnv<'l>,
    _class: JClass<'l>,
    base_path: JString<'l>,
    device_id: JString<'l>,
    name: JString<'l>,
    color: JString<'l>,
) -> jstring {
    run_jni(&mut env, "define tag", |env| {
        define_tag_inner(env, &base_path, &device_id, &name, &color)
    })
}
#[unsafe(no_mangle)]
pub extern "system" fn Java_cc_starrytea_horologium_Native_actions_modify_tag<'l>(
    mut env: JNIEnv<'l>,
    _class: JClass<'l>,
    base_path: JString<'l>,
    device_id: JString<'l>,
    from: JString<'l>,
    tags: JString<'l>,
) -> jstring {
    run_jni(&mut env, "define tag", |env| {
        modify_tag_inner(env, &base_path, &device_id, &from, &tags)
    })
}
