#		Install Variscite Yocto v6.18.20 for i.MX95 on Ubuntu 22.04 host PC


#   Prepare Yocto
# Release https://dev.variscite.com/dart-mx95/mx95-yocto-wrynose-6.18.20_2.0.0-v1.1/release-notes
# Yocto								Wrynose 6.0
# System Manager	https://github.com/varigit/imx-sm	lf-6.18.20-2.0.0_var01
# U-Boot		https://github.com/varigit/uboot-imx	lf_v2026.04_6.18.20-2.0.0_var01
# Kernel		https://github.com/varigit/linux-imx	lf-6.18.y_6.18.20-2.0.0_var01

# https://dev.variscite.com/dart-mx95/mx95-yocto-wrynose-6.18.20_2.0.0-v1.1/yocto-build-release

# 500 GB disk space required, 19.3 mln files
# 690 GB disk space with toolchain/SDK, 27,3 mln files

  # First time compile
sudo apt update
sudo apt upgrade
sudo apt install python3 python3-pip python3-pexpect python3-git python3-jinja2 python3-subunit git liblz4-tool \
  python3-jinja2 python3-subunit curl zstd chrpath diffstat

# Ubuntu 22.04:
sudo apt install python-is-python3

# Ubuntu 24.04+ - disable additional unprivileged user namespace restrictions:
cat /proc/sys/kernel/apparmor_restrict_unprivileged_userns
#> 1
echo 0 | sudo tee /proc/sys/kernel/apparmor_restrict_unprivileged_userns

locale -a | grep en_US
#> en_US.utf8
# if not, use:
sudo locale-gen en_US.UTF-8 
sudo update-locale LANG=en_US.UTF-8

git config --list
git config --global user.name "<username>"
git config --global user.email "<email>"

mkdir -p ~/bin/
curl https://commondatastorage.googleapis.com/git-repo-downloads/repo > ~/bin/repo
chmod a+x ~/bin/repo
export PATH=~/bin:$PATH

mkdir ~/var-fsl-yocto-imx95
cd ~/var-fsl-yocto-imx95

# fix repo bug
git config --global http.version HTTP/1.1

repo init -u https://github.com/varigit/variscite-bsp-platform -b wrynose -m imx-6.18.20-2.0.0.xml
#> Enable color display in this user account (y/N)? y
repo sync -j$(nproc)

cat sources/meta-variscite-bsp-imx/conf/machine/imx95-var-dart.conf | grep OEI_DDR_CONFIG
#> OEI_DDR_CONFIG ?= "lpddr5_8gb_6400mbps_train_timing"  # for 8GB RAM

# Enable M7 and System Manager on M33 debug UART
nano sources/meta-variscite-bsp-imx/conf/machine/imx95-var-dart.conf
# ----------------------------------------
# change:
# SYSTEM_MANAGER_CONFIG = "mx95evk"
# to:
SYSTEM_MANAGER_CONFIG = "dart-mx95-m7"
# or - for System Manager M33 debug:
SYSTEM_MANAGER_CONFIG = "dart-mx95-m7deb"
# ----------------------------------------

MACHINE=imx95-var-dart DISTRO=fsl-imx-xwayland . var-setup-release.sh build_xwayland
#> q, y, Enter

# Add meta layer to Yocto layers
git clone https://github.com/jsjsjs000/imx95-variscite-yocto-machine-learning-image.git ../sources/meta-pco-ml

nano conf/bblayers.conf
# ----------------------------------------
BBLAYERS += "${BSPDIR}/sources/meta-pco-ml"
# ----------------------------------------

nano conf/local.conf
# ----------------------------------------
# home PC: 32 GB / 4 core = 8 GB/core
BB_NUMBER_THREADS = "4"
PARALLEL_MAKE = "-j 4"

# PCO PC (64 GB RAM): 54 GB (WSL) / 8 core = 6.75 GB/core
BB_NUMBER_THREADS = "8"
PARALLEL_MAKE = "-j 8"

# Fix QT fetch problem (git protocol)
QT_GIT_PROTOCOL = "https"
# ----------------------------------------

cd ..


  # Next time compile
cd ~/var-fsl-yocto-imx95/
source setup-environment build_xwayland

echo "alias yocto-var-imx95='cd ~/var-fsl-yocto-imx95/; source setup-environment build_xwayland'" >> ~/.bashrc

bitbake fsl-image-qt6

ll tmp/work/imx95_var_dart-poky-linux/fsl-image-qt6/1.0/deploy-fsl-image-qt6-image-complete/fsl-image-qt6-imx95-var-dart.rootfs.wic.zst
ll tmp/work/imx95_var_dart-poky-linux/fsl-image-qt6/1.0/deploy-fsl-image-qt6-image-complete/fsl-image-qt6-imx95-var-dart.rootfs-20260903055123.wic.zst
#> 1.7GB

ll tmp/work/imx95_var_dart-poky-linux/fsl-image-qt6/1.0/deploy-fsl-image-qt6-image-complete/fsl-image-qt6-imx95-var-dart.rootfs.wic
ll tmp/work/imx95_var_dart-poky-linux/fsl-image-qt6/1.0/deploy-fsl-image-qt6-image-complete/fsl-image-qt6-imx95-var-dart.rootfs-20260903055123.wic
#> 10GB


bitbake pco-ml-image

ll tmp/work/imx95_var_dart-poky-linux/pco-ml-image/1.0/deploy-pco-ml-image-image-complete/pco-ml-image-imx95-var-dart.rootfs.wic.zst
ll tmp/work/imx95_var_dart-poky-linux/pco-ml-image/1.0/deploy-pco-ml-image-image-complete/pco-ml-image-imx95-var-dart.rootfs-20261208143109.wic.zst
#> 1.7GB

ll tmp/work/imx95_var_dart-poky-linux/pco-ml-image/1.0/deploy-pco-ml-image-image-complete/pco-ml-image-imx95-var-dart.rootfs.wic
ll tmp/work/imx95_var_dart-poky-linux/pco-ml-image/1.0/deploy-pco-ml-image-image-complete/pco-ml-image-imx95-var-dart.rootfs-20261208143109.wic
#> 11GB


# bootloader fsl-image-qt6
ll tmp/deploy/images/imx95-var-dart/imx-boot
#> tmp/deploy/images/imx95-var-dart/imx-boot -> imx-boot-imx95-var-dart-sd.bin-flash_a55
ll tmp/deploy/images/imx95-var-dart/imx-boot-imx95-var-dart-sd.bin-flash_a55
#> 2 MB


  # Troubleshooting
pkill -f bitbake


  # Compile toolchain SDK
bitbake meta-toolchain-qt6

ll -h tmp/deploy/sdk/fsl-imx-xwayland-glibc-x86_64-meta-toolchain-qt6-armv8-2a-imx95-var-dart-toolchain-6.18-wrynose.sh
#> 3 GB

sh fsl-imx-xwayland-glibc-x86_64-meta-toolchain-qt6-armv8-2a-imx95-var-dart-toolchain-6.18-wrynose.sh
#> Enter target directory for SDK (default: /opt/fsl-imx-xwayland/6.18-wrynose): 

#> 18.5 GB

echo "alias var-imx95='source /opt/fsl-imx-xwayland/6.18-wrynose/environment-setup-armv8-2a-poky-linux; export LDFLAGS='" >> ~/.bashrc


  # Use toolchain SDK
source /opt/fsl-imx-xwayland/6.18-wrynose/environment-setup-armv8-2a-poky-linux
export LDFLAGS=


  # Copy from WSL to Windows and to Laptop
# copy file from WSL to Windows
wsl ls /home/p2119
pushd \\wsl$\Ubuntu-22.04\
#> Z:\>

cd /d c:\Users\p2119\Downloads\
copy z:\home\p2119\var-fsl-yocto-imx95\build_xwayland\tmp\work\imx95_var_dart-poky-linux\fsl-image-qt6\1.0\deploy-fsl-image-qt6-image-complete\fsl-image-qt6-imx95-var-dart.rootfs-20260903055123.wic.zst .

copy z:\home\p2119\var-fsl-yocto-imx95\build_xwayland\tmp\deploy\sdk\fsl-imx-xwayland-glibc-x86_64-meta-toolchain-qt6-armv8-2a-imx95-var-dart-toolchain-6.18-wrynose.sh .

copy z:\home\p2119\var-fsl-yocto-imx95\build_xwayland\tmp\deploy\images\imx95-var-dart\imx-boot-imx95-var-dart-sd.bin-flash_a55 .

popd

# download from PC to laptop
scp p2119@10.0.5.64:Downloads/fsl-image-qt6-imx95-var-dart.rootfs-20260903055123.wic.zst .
scp p2119@10.0.5.64:Downloads/fsl-imx-xwayland-glibc-x86_64-meta-toolchain-qt6-armv8-2a-imx95-var-dart-toolchain-6.18-wrynose.sh .
scp p2119@10.0.5.64:Downloads/imx-boot-imx95-var-dart-sd.bin-flash_a55 .


  # Write SD card image
# cd '/home/p2119/jarsulk-pco/sd cards images/Variscite i.MX95/'
sync; umount /media/$USER/boot; umount /media/$USER/root
lsblk -e7
sdcard=/dev/mmcblk0

image_file=fsl-image-qt6-imx95-var-dart.rootfs-20260903055123.wic.zst
image_file=pco-ml-image-imx95-var-dart.rootfs-20261208143109.wic.zst

zstdcat $image_file | pv | sudo dd of=$sdcard bs=1M && sync


  # Write bootloader to SD card
cd tmp/deploy/images/imx95-var-dart/
sudo dd if=imx-boot-imx95-var-dart-sd.bin-flash_a55 \
        of=/dev/mmcblk0 \
        bs=1K seek=32 conv=fsync


  # Read bootloader from SD card
sudo dd if=/dev/mmcblk0 bs=1K skip=32 count=4 status=none | hexdump -C | head -30


  # Write bootloader from .wic to SD card
# unpack .wic and write bootloader to SD card
zstd -d mx95-yocto-scarthgap-6.6.52_2.2.0-v1.1.wic.zst
sudo losetup -Pf --show mx95-yocto-scarthgap-6.6.52_2.2.0-v1.1.wic
#> lsblk /dev/loop7

loop=/dev/loop7
loopp1=/dev/loop7p1
mnt=/mnt/mx95

sudo mkdir -p $mnt
sudo mount $loopp1 $mnt

find $mnt/opt -iname '*imx-boot*' -o -iname '*flash_a55*'
#> $mnt/opt/images/Yocto/imx-boot-sd.bin

cp $mnt/opt/images/Yocto/imx-boot-sd.bin .

sudo umount $mnt
sudo losetup -d $loop

sdcard=/dev/mmcblk0
sudo dd if=imx-boot-sd.bin of=$sdcard bs=1K seek=32 conv=fsync; sync
