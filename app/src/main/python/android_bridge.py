"""Android-facing adapter for the original MOOC and resource-library clients."""
import json
import os
import threading

_lock = threading.RLock()
_clients = {}


def configure(log_dir):
    """Set the writable Android app-private log directory before importing client modules."""
    path = os.path.abspath(str(log_dir))
    os.makedirs(path, exist_ok=True)
    os.environ["MOOC_WORK_ANSWER_LOG_DIR"] = path
    return path


def _dump(value):
    return json.dumps(value, ensure_ascii=False, default=str)


def login(platform, username="", password="", token=""):
    platform = str(platform).lower()
    if platform not in ("mooc", "resource"):
        raise ValueError("未知平台")
    if not token and (not username or not password):
        raise ValueError("请填写账号和密码，或提供 OAuth token")
    # Import only after configure() has supplied Android's writable files directory.
    if platform == "mooc":
        from AIMoocMain.api import AIMoocApi
        client = AIMoocApi(token=token or None, username=username or None, password=password or None)
        profile = client.user_info
    else:
        from ZYKMoocMain.api import ZYKMoocApi
        client = ZYKMoocApi(username=username or "", password=password or "", token=token or None)
        profile = getattr(client, "user_info", {}) or {"student_id": getattr(client, "student_id", "")}
    with _lock:
        _clients[platform] = client
    return _dump({"ok": True, "platform": platform, "profile": profile})


def courses(platform):
    with _lock:
        client = _clients.get(str(platform).lower())
    if client is None:
        raise RuntimeError("请先登录")
    result = client.my_course_list_all()
    rows = result.get("rows", []) if isinstance(result, dict) else []
    safe_rows = [{
        "id": row.get("id") or row.get("courseInfoId"),
        "courseId": row.get("courseId"),
        "name": row.get("courseName") or row.get("name") or "未命名课程",
        "teacher": row.get("displayName") or row.get("presidingTeacher") or "",
        "progress": row.get("studySpeed") or row.get("studyTime") or "",
        "courseInfoName": row.get("courseInfoName") or ""
    } for row in rows if isinstance(row, dict)]
    return _dump({"total": len(safe_rows), "rows": safe_rows})


def run_learning(platform, skip_text="", mode="normal"):
    platform = str(platform).lower()
    with _lock:
        client = _clients.get(platform)
    if client is None:
        raise RuntimeError("请先登录")
    if platform == "mooc":
        from AIMoocMain.main import AIMoocHandler
        handler = AIMoocHandler(client=client, jump_content=skip_text, learning_mode=mode)
    else:
        from ZYKMoocMain.main import ZYKMoocHandler
        handler = ZYKMoocHandler(client=client, jump_content=skip_text)
    return _dump({"ok": bool(handler.success), "stats": handler.stats})
