import importlib.util
from pathlib import Path
import unittest
from unittest.mock import patch

spec = importlib.util.spec_from_file_location('check_project', Path(__file__).parents[1] / 'check_project.py')
project = importlib.util.module_from_spec(spec)
spec.loader.exec_module(project)


class PortableDocumentation(unittest.TestCase):
    def test_utf8_documents_under_windows_default_code_page(self):
        original = Path.open

        def windows_default(path, mode='r', buffering=-1, encoding=None, errors=None, newline=None):
            if 'b' not in mode and encoding in (None, 'locale'):
                encoding = 'cp1252'
            return original(path, mode, buffering, encoding, errors, newline)

        with patch.object(Path, 'open', windows_default):
            project.check(project.ROOT)
