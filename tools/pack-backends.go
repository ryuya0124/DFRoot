// Run from the repository root: go run ./tools/pack-backends.go
// The output is committed so Android builds do not require Go or xz.
package main

import (
	"archive/tar"
	"crypto/sha256"
	"fmt"
	"io"
	"os"
	"os/exec"
	"path/filepath"
	"time"
)

var backends = []struct {
	name string
	sha  string
}{
	{"kernelsu-next.ksud", "ba2b3e8ba56911ee1a93c695fd95695d70502ec5b8af325c146de4d10909f74e"},
	{"kernelsu-next-uapi5.ksud", "a0e33f2a6f0710781f40925f3d2fdb16f5e515523242a96c41cd8aca95224425"},
	{"kernelsu.ksud", "ab76887f0e45cf68ed886897950493fad6a131693820eec55f6c58ebc355fe95"},
	{"kowsu.ksud", "0983ceea1ae3f7bf69be10919eba8db10e5e72433acbf56275c69df45f25f9a1"},
	{"resukisu.ksud", "6c8a29e28d1826323580995c49d617579fcf18a99e072b99c9006404645a0698"},
	{"sukisu.ksud", "729cd0bf26df94b45313d851194df7d82086ff8fd3f68b9f9a985500fe12e54f"},
}

func run() error {
	tarFile, err := os.CreateTemp("", "dfroot-backends-*.tar")
	if err != nil {
		return err
	}
	defer os.Remove(tarFile.Name())
	defer tarFile.Close()
	tw := tar.NewWriter(tarFile)
	for _, backend := range backends {
		path := filepath.Join("backends", "pinned", backend.name)
		file, err := os.Open(path)
		if err != nil {
			return err
		}
		info, err := file.Stat()
		if err != nil {
			file.Close()
			return err
		}
		data, err := io.ReadAll(file)
		file.Close()
		if err != nil {
			return err
		}
		if fmt.Sprintf("%x", sha256.Sum256(data)) != backend.sha {
			return fmt.Errorf("unexpected backend hash: %s", backend.name)
		}
		header := &tar.Header{
			Name: backend.name, Mode: 0644, Size: info.Size(),
			ModTime: time.Unix(0, 0), Format: tar.FormatUSTAR,
		}
		if err := tw.WriteHeader(header); err != nil {
			return err
		}
		if _, err := tw.Write(data); err != nil {
			return err
		}
	}
	if err := tw.Close(); err != nil {
		return err
	}
	if err := tarFile.Sync(); err != nil {
		return err
	}
	if _, err := tarFile.Seek(0, io.SeekStart); err != nil {
		return err
	}
	out := filepath.Join("app", "src", "main", "assets", "backends.tar.xz")
	temp, err := os.CreateTemp(filepath.Dir(out), "backends-*.xz")
	if err != nil {
		return err
	}
	defer os.Remove(temp.Name())
	defer temp.Close()
	command := exec.Command("xz", "-9e", "-T1", "-c")
	command.Stdin = tarFile
	command.Stdout = temp
	command.Stderr = os.Stderr
	if err := command.Run(); err != nil {
		return err
	}
	if err := temp.Sync(); err != nil {
		return err
	}
	if err := os.Rename(temp.Name(), out); err != nil {
		return err
	}
	fmt.Println(out)
	return nil
}

func main() {
	if err := run(); err != nil {
		fmt.Fprintln(os.Stderr, err)
		os.Exit(1)
	}
}
