# -*- coding: utf-8 -*-
import datetime
import logging
import os
import sys


def is_dev_mode() -> bool:
    """命令行是否带 -dev / --dev"""
    return any(arg in ("-dev", "--dev") for arg in sys.argv[1:])


def _console_formatter() -> logging.Formatter:
    """控制台格式：-dev 保留时间戳；正式模式只输出消息。"""
    if is_dev_mode():
        return logging.Formatter('[%(asctime)s] :: %(message)s')
    return logging.Formatter('%(message)s')


def _log_file_path() -> str:
    """优先使用 Android 宿主传入的应用私有目录，避免写入只读根目录。"""
    log_dir = os.environ.get("MOOC_WORK_ANSWER_LOG_DIR")
    if log_dir:
        os.makedirs(log_dir, exist_ok=True)
        return os.path.join(
            log_dir,
            'mooc-work-answer-log_{t}.log'.format(
                t=datetime.datetime.now().strftime('%Y-%m-%d')
            )
        )
    # 命令行运行时仍将日志放在当前工作目录，保持原项目行为。
    return './mooc-work-answer-log_{t}.log'.format(
        t=datetime.datetime.now().strftime('%Y-%m-%d')
    )


class Logger:
    def __init__(self, name):
        self.logger = logging.getLogger(name)
        self.logger.setLevel(level=logging.DEBUG)

        has_console = any(type(h) is logging.StreamHandler for h in self.logger.handlers)
        if not has_console:
            ch = logging.StreamHandler()
            ch.setLevel(logging.INFO)
            ch.setFormatter(_console_formatter())
            self.logger.addHandler(ch)

        # 文件日志始终带完整上下文；Android 下写入应用私有目录。
        if not any(isinstance(h, logging.FileHandler) for h in self.logger.handlers):
            formatter = logging.Formatter(
                '[%(asctime)s][%(thread)d][%(filename)s][line: %(lineno)d][%(levelname)s] :: %(message)s')
            fh = logging.FileHandler(_log_file_path(), encoding='utf-8')
            fh.setLevel(logging.DEBUG)
            fh.setFormatter(formatter)
            self.logger.addHandler(fh)

    def get_log(self):
        return self.logger
