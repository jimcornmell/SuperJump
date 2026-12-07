To release:

* Edit [CHANGELOG.md](CHANGELOG.md)
* Edit [gradle.properties](gradle.properties)
* Commit everything:

```bash
gcam "v1.1.2 Added new jumpers for IP and MAC addresses"
```

* Tidy commits:

```bash
grb -i --root
```

* Add a tag:

```bash
gta v1.1.2 -m "Added new jumpers for IP and MAC addresses"
```

* Push:

```bash
gpot
```
