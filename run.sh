set -euo pipefail

#created a helper to run the javafx app via Maven 

PROJECT_ROOT="$(cd "$(dirname "$0")" && pwd)"
cd "$PROJECT_ROOT"

echo "Project root: $PROJECT_ROOT"

#check to make sure that java is installed
if ! command -v java >/dev/null 2>&1; then
  echo "ERROR: 'java' not found. Install a JDK (Java 21 recommended)."
  exit 1
fi

JAVA_VERSION_RAW=$(java -version 2>&1 | head -n 1)
echo "Java: $JAVA_VERSION_RAW"

#check to make sure that java 21 is installed and is being used
if java -version 2>&1 | grep -q "version \"21"; then
  echo "Detected Java 21"
else
  echo "Warning: Java 21 not detected. Project is configured for Java 21."
fi

#check for maven 
if ! command -v mvn >/dev/null 2>&1; then
  echo "ERROR: 'mvn' not found. Install Maven (e.g., 'brew install maven')."
  exit 1
fi

MAVEN_VERSION=$(mvn -v | head -n 1)
echo "Maven: $MAVEN_VERSION"

#detects OS and computer architecture
OS_NAME="$(uname -s | tr '[:upper:]' '[:lower:]')"
ARCH_NAME="$(uname -m)"

JAVA_FX_PLATFORM=""
if [[ "$OS_NAME" == "darwin" ]]; then
  if [[ "$ARCH_NAME" == "arm64" || "$ARCH_NAME" == "aarch64" ]]; then
    JAVA_FX_PLATFORM="mac-aarch64"
  else
    JAVA_FX_PLATFORM="mac"
  fi
elif [[ "$OS_NAME" == "linux" ]]; then
  if [[ "$ARCH_NAME" == "aarch64" ]]; then
    JAVA_FX_PLATFORM="linux-aarch64"
  else
    JAVA_FX_PLATFORM="linux"
  fi
elif [[ "$OS_NAME" == "mingw32" || "$OS_NAME" == "cygwin" || "$OS_NAME" == "msys" ]]; then
  JAVA_FX_PLATFORM="win"
else
  JAVA_FX_PLATFORM="mac"
fi

echo "Detected OS: $OS_NAME, ARCH: $ARCH_NAME -> using javafx.platform=$JAVA_FX_PLATFORM"

#temp jvm options added to reduce "Unsafe/internal-access warnings"
MAVEN_OPTS="${MAVEN_OPTS:-} --add-opens=java.base/jdk.internal.misc=ALL-UNNAMED --add-opens=java.base/sun.misc=ALL-UNNAMED --enable-native-access=javafx.graphics"
export MAVEN_OPTS

echo "Running: mvn clean javafx:run -Djavafx.platform=$JAVA_FX_PLATFORM"
echo "(MAVEN_OPTS: ${MAVEN_OPTS})"
mvn clean javafx:run -Djavafx.platform="$JAVA_FX_PLATFORM"

echo "If you see native library architecture errors (UnsatisfiedLinkError), clear OpenJFX native cache and retry:"
echo "  rm -rf ~/.openjfx/cache/*"
