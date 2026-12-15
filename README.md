# vendor/graphium

GraphiumOS vendor configuration, included in every product build.

- `config/common.mk`: the list of GraphiumOS packages. It's inherited from
  `build/make/target/product/aosp_product.mk`, which the emulator
  (`sdk_phone64_x86_64`) and all Pixel products (e.g. `frankel`) inherit.
- `prebuilt/apps/<App>/`: prebuilt GraphiumOS apps (APK, privapp permissions,
  sysconfig), one `Android.bp` per app.

To add an app, add its module to `PRODUCT_PACKAGES` in `config/common.mk`.
Prebuilt apps go in `prebuilt/apps/<App>/` with an `Android.bp`.
