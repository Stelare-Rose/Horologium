use std::path::PathBuf;

use horologium_lib::{
    actions::Actions,
    types::{Color, Project},
};
use jni::{
    JNIEnv,
    objects::{JClass, JString},
    sys::jstring,
};

use crate::{
    utils::{json, opt_string},
    wrapper::run_jni,
};

fn define_project_inner(
    env: &mut JNIEnv,
    base_path: &JString,
    device_id: &JString,
    name: &JString,
    color: &JString,
    body: &JString,
) -> anyhow::Result<String> {
    let base_path: String = env.get_string(base_path)?.into();
    let device_id: String = env.get_string(device_id)?.into();
    let name: String = env.get_string(name)?.into();
    let color: Vec<Color> = json(env, color)?;
    let body: Option<String> = opt_string(env, body)?;

    let actions = Actions::new(PathBuf::from(base_path), device_id)?;
    let id = actions.define_project(name, color, body)?;
    Ok(id.id)
}

fn modify_project_inner(
    env: &mut JNIEnv,
    base_path: &JString,
    device_id: &JString,
    from: &JString,
    project: &JString,
) -> anyhow::Result<String> {
    let base_path: String = env.get_string(base_path)?.into();
    let device_id: String = env.get_string(device_id)?.into();
    let from: String = env.get_string(from)?.into();
    let project: Project = json(env, project)?;

    let actions = Actions::new(PathBuf::from(base_path), device_id)?;
    let id = actions.modify_project(&PathBuf::from(from), project)?;
    Ok(id.id)
}

fn complete_project_inner(
    env: &mut JNIEnv,
    base_path: &JString,
    device_id: &JString,
    target: &JString,
) -> anyhow::Result<String> {
    let base_path: String = env.get_string(base_path)?.into();
    let device_id: String = env.get_string(device_id)?.into();
    let target: String = env.get_string(target)?.into();

    let actions = Actions::new(PathBuf::from(base_path), device_id)?;
    let id = actions.complete_project(&PathBuf::from(target))?;

    Ok(id.id)
}
#[unsafe(no_mangle)]
pub extern "system" fn Java_cc_starrytea_horologium_Native_actions_define_project<'l>(
    mut env: JNIEnv<'l>,
    _class: JClass<'l>,
    base_path: JString<'l>,
    device_id: JString<'l>,
    name: JString<'l>,
    color: JString<'l>,
    body: JString<'l>,
) -> jstring {
    run_jni(&mut env, "define project", |env| {
        define_project_inner(env, &base_path, &device_id, &name, &color, &body)
    })
}

#[unsafe(no_mangle)]
pub extern "system" fn Java_cc_starrytea_horologium_Native_actions_modify_project<'l>(
    mut env: JNIEnv<'l>,
    _class: JClass<'l>,
    base_path: JString<'l>,
    device_id: JString<'l>,
    from: JString<'l>,
    project: JString<'l>,
) -> jstring {
    run_jni(&mut env, "modify project", |env| {
        modify_project_inner(env, &base_path, &device_id, &from, &project)
    })
}
#[unsafe(no_mangle)]
pub extern "system" fn Java_cc_starrytea_horologium_Native_actions_complete_project<'l>(
    mut env: JNIEnv<'l>,
    _class: JClass<'l>,
    base_path: JString<'l>,
    device_id: JString<'l>,
    target: JString<'l>,
) -> jstring {
    run_jni(&mut env, "complete project", |env| {
        complete_project_inner(env, &base_path, &device_id, &target)
    })
}
