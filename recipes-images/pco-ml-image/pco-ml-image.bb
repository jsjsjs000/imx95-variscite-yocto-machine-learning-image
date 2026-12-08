DESCRIPTION = "PCO image for testing Vision4CE and machine learning."
LICENSE = "MIT"

# based on fsl-image-qt5.bb

require recipes-fsl/images/fsl-image-gui.bb

inherit populate_sdk_qt6

CONFLICT_DISTRO_FEATURES = "directfb"

IMAGE_INSTALL += " \
    packagegroup-qt6-imx \
    tzdata \
    ${IMAGE_INSTALL_OPENCV} \
"

IMAGE_INSTALL_OPENCV              = ""
IMAGE_INSTALL_OPENCV:imxgpu       = "${IMAGE_INSTALL_OPENCV_PKGS}"
IMAGE_INSTALL_OPENCV:mx93-nxp-bsp = "${IMAGE_INSTALL_OPENCV_PKGS}"
IMAGE_INSTALL_OPENCV_PKGS = " \
    opencv-apps \
    opencv-samples \
    python3-opencv \
"

# Due to the Qt samples the resulting image will not fit the default NAND size.
# Removing default ubi creation for this image
IMAGE_FSTYPES:remove = "multiubi"

# ----------------------------------------
IMAGE_INSTALL:append = "\
	htop iotop apt zip xz mc nano lsof tcpdump netcat socat screen tree minicom openvpn \
	openssl libmcrypt \
	python3 python3-pip python3-requests python3-fcntl python3-pygobject \
	opencv opencv-samples opencv-apps python3-opencv \
	gstreamer1.0 gstreamer1.0-plugins-good gstreamer1.0-plugins-bad \
	pco-ml \
	proftpd uftp vsftpd \
    qtcharts \
"
#   gstreamer1.0-plugins-bad-opencv

IMAGE_INSTALL:append = " gstreamer1.0-rtsp-server glfw boost freetype liberation-fonts"
PACKAGECONFIG:append:pn-glfw = " wayland"
