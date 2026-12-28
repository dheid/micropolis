"""Fetches the recorded instruments of the music, each from a fixed version.

uv run python tools/music/libraries.py

They take about 5 GB in ~/.local/share/micropolis/sfz, or in the folder that the
variable MICROPOLIS_SFZ names, and all checkouts share them. What is there is not
fetched again. tools/music/SOURCES.md names the authors and the licences.
"""

import argparse
import hashlib
import os
import shutil
from pathlib import Path
from typing import NamedTuple

import programs

FOLDER = Path(
    os.environ.get("MICROPOLIS_SFZ", Path.home() / ".local/share/micropolis/sfz")
)
DOWNLOAD_SECONDS = 3600
GITHUB = "https://github.com"
FREEPATS = "https://freepats.zenvoid.org/Organ"
CHOIR = f"{GITHUB}/thepok/epic-choir/releases/download/v1.0/epic-choir-v1.0"
DONE = ".complete"  # holds the version of a library that is there in full


class Repository(NamedTuple):
    """A library in Git, of which only some folders are fetched."""

    address: str
    commit: str
    folders: tuple[str, ...] = ("/*",)  # patterns as in .gitignore

    def version(self) -> str:
        """Changes when another content has to be fetched."""
        return "\n".join([self.commit, *self.folders])

    def fetch(self, target: Path) -> None:
        """Puts the files into an empty folder."""

        def git(*words: object) -> None:
            programs.run("git", "-C", target, *words, timeout=DOWNLOAD_SECONDS)

        git("init", "--quiet")
        # Some libraries ask for other line ends in every file, which breaks recordings
        (target / ".git/info/attributes").write_text("* -text\n")
        git("remote", "add", "origin", self.address)
        git("sparse-checkout", "set", "--no-cone", *self.folders)
        git(
            "fetch",
            "--quiet",
            "--depth",
            1,
            "--filter=blob:none",
            "origin",
            self.commit,
        )
        git("-c", "advice.detachedHead=false", "checkout", "--quiet", self.commit)
        shutil.rmtree(target / ".git")  # as large as the files


class Archive(NamedTuple):
    """A file with a library or a part of it."""

    address: str
    checksum: str  # SHA-256


class Archives(NamedTuple):
    """A library that is published as files."""

    files: tuple[Archive, ...]

    def version(self) -> str:
        """Changes when another content has to be fetched."""
        return "\n".join(file.checksum for file in self.files)

    def fetch(self, target: Path) -> None:
        """Puts the files into an empty folder."""
        for address, checksum in self.files:
            path = target / address.rpartition("/")[2]
            programs.run(
                *("curl", "--fail", "--location", "--silent", "--show-error"),
                *("--output", path, address),
                timeout=DOWNLOAD_SECONDS,
            )
            unpack(path, checksum)


STRUCK = "/Idiophones/Struck Idiophones"
DRUMS = "/Membranophones/Struck Membranophones"
SFZ_INSTRUMENTS = f"{GITHUB}/sfzinstruments"
LIBRARIES: dict[str, Repository | Archives] = {
    "vcsl": Repository(
        f"{GITHUB}/sgossner/VCSL",
        "dfcf4a4918771eee884b96ad4493de82ef84daf6",
        (
            "/LICENSE*",
            "/Chordophones/Zithers/Grand Piano, Steinway B*",
            "/Electrophones/TX81Z*",
            *(
                f"{STRUCK}/{name}*"
                for name in (
                    "Cabasa",
                    "Claps",
                    "Guiro",
                    "Marimba",
                    "Shaker",
                    "Tambourine",
                    "Vibraphone",
                    "Woodblock",
                    "Xylophone",
                )
            ),
            *(
                f"{DRUMS}/{name}*"
                for name in ("Bass Drum", "Bongos", "Conga", "Frame Drum", "Tom ")
            ),
        ),
    ),
    "vsco": Repository(
        f"{GITHUB}/sgossner/VSCO-2-CE",
        "6dd651d55dde97fd4028699be9d4481f26917891",
        ("/*.sfz", "/LICENSE*", "/Strings", "/Brass", "/Woodwinds", "/Percussion"),
    ),
    "virtuosity-drums": Repository(
        f"{SFZ_INSTRUMENTS}/virtuosity_drums",
        "9f04cf9a734527edfbb0a4eee1f674e45bbf71bc",
        ("/*", "!/Samples/lofi", "!/Samples/perc", "!/GUI"),
    ),
    "swirly-drums": Repository(
        f"{SFZ_INSTRUMENTS}/karoryfer.swirly-drums",
        "c40dafe0011cb2e54c0c220ff0fa308a11fc60f5",
        ("/*", "!/Samples/wetter", "!/GUI"),
    ),
    "electric-bass": Repository(
        f"{SFZ_INSTRUMENTS}/karoryfer.black-and-blue-basses",
        "6e7d674cdb41be7a54dbccb15472401ad01099b9",
        ("/license", "/Programs", "/Samples/darkblack"),
    ),
    "growly-bass": Repository(
        f"{SFZ_INSTRUMENTS}/karoryfer.growlybass",
        "4f483268fc66b5a6d5781d421c0d11b8d08d3fc6",
    ),
    "fretless-bass": Repository(
        f"{GITHUB}/cleary/samples-flbass", "f0c5f4ee19c2825060a5d5bfda9508f601e81b20"
    ),
    "meatbass": Repository(
        f"{SFZ_INSTRUMENTS}/karoryfer.meatbass",
        "ac9e859564bda286ab5ec672d00ff1aa2fef2895",
        ("/*", "!/GUI"),
    ),
    "cello": Repository(
        f"{SFZ_INSTRUMENTS}/karoryfer-bigcat.cello",
        "6fd75fbfc1dbb3109bf26220ba1adea46188a18b",
        ("/*", "!/GUI", "!/Samples/pizzcato"),
    ),
    "guitars": Repository(
        f"{SFZ_INSTRUMENTS}/karoryfer.black-and-green-guitars",
        "b3b3249d37dc977a1a297bd2dc053e6d9b6b805c",
        ("/LICENSE", "/readme.txt", "/Programs", "/Samples/black/ord"),
    ),
    "solo-sax": Repository(
        f"{SFZ_INSTRUMENTS}/MTG.SoloSax", "b494d256549b3d088fdec176ce82867f8a1f58b2"
    ),
    "rhodes": Repository(
        f"{SFZ_INSTRUMENTS}/jlearman.jRhodes3d",
        "4508215a0ec6613a2af19d6f4dc7b329e0e7bba0",
    ),
    "fm-piano": Repository(
        f"{GITHUB}/freepats/fm-piano1", "89a92d10b47aea841597408f5cf2e9c8164ecb00"
    ),
    "new-age": Repository(
        f"{GITHUB}/freepats/new-age", "f277fa2463180f2aee6f481c3d08644533f3ce98"
    ),
    "drum-machine": Repository(
        f"{GITHUB}/freepats/synthesizer-percussion",
        "39bbabce8e0e10aa259d5d94fca329f668733185",
    ),
    "celesta": Repository(
        f"{GITHUB}/Digital-Defiance/copyist-celesta",
        "b156e4645c686e75b4e742081f220b77414f33bd",
    ),
    "drawbar-organ": Archives(
        (
            Archive(
                f"{FREEPATS}/DrawbarOrganEmulation/"
                "DrawbarOrganEmulation-SFZ-20190712.tar.xz",
                "e2da18b0a4d13be7020037e18e4a719387433357e7603d0773990e794dcf5d0f",
            ),
        )
    ),
    "percussive-organ": Archives(
        (
            Archive(
                f"{FREEPATS}/PercussiveOrganEmulation/"
                "PercussiveOrganEmulation-SFZ-20190715.tar.xz",
                "c4841f2e7f352692cf14a85a96bd1f40a9ea7a9e2a9ce3512606885d000978c8",
            ),
        )
    ),
    "choir": Archives(
        (
            Archive(
                f"{CHOIR}-S.zip",
                "06943e75d638ccaf630eedff51cf177fe5bbd87b4ce7fe799c4db46b8df48209",
            ),
            Archive(
                f"{CHOIR}-A.zip",
                "a0ab193e78f45a9e8925280bc19b6dfee215b87f968481d14fd3dcbb2d58b7cf",
            ),
            Archive(
                f"{CHOIR}-T.zip",
                "72a8cbe9e7ee8e99a49ad0e771c70b4bcd0b7ac6f23cfd75bf8376c03257a26f",
            ),
            Archive(
                f"{CHOIR}-B.zip",
                "3f78e9b59018dc2ef45bb30d1b57cb68f22768d15e1f1c1a4f93d0b5e4b3002f",
            ),
        )
    ),
}


def unpack(archive: Path, checksum: str) -> None:
    """Unpacks a file beside itself and removes it, if it is the expected one."""
    found = hashlib.sha256(archive.read_bytes()).hexdigest()
    if found != checksum:
        message = f"{archive.name} has the checksum {found} instead of {checksum}"
        raise SystemExit(message)
    if archive.suffix == ".zip":
        shutil.unpack_archive(archive, archive.parent)
    else:
        shutil.unpack_archive(archive, archive.parent, filter="data")
    archive.unlink()


def is_complete(name: str, folder: Path) -> bool:
    """Whether the library is there in the version that this script names."""
    done = folder / name / DONE
    return done.is_file() and done.read_text() == LIBRARIES[name].version()


def fetch(name: str, folder: Path) -> None:
    """Fetches a library beside its place, so that a cut off one is never used."""
    begun = folder / f"{name}.part"
    shutil.rmtree(begun, ignore_errors=True)
    begun.mkdir(parents=True)
    LIBRARIES[name].fetch(begun)
    (begun / DONE).write_text(LIBRARIES[name].version())
    shutil.rmtree(folder / name, ignore_errors=True)
    begun.rename(folder / name)


def main() -> int:
    """Fetches the libraries that are missing or have another version."""
    parser = argparse.ArgumentParser(
        description="Fetches the instruments of the music."
    )
    parser.add_argument(
        "library", nargs="*", help="only these: " + ", ".join(LIBRARIES)
    )
    names = parser.parse_args().library or list(LIBRARIES)
    for name in names:
        if is_complete(name, FOLDER):
            print(f"{name}: is there")
            continue
        print(f"{name}: fetching", flush=True)
        fetch(name, FOLDER)
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
