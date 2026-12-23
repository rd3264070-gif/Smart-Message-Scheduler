
#include <jni.h>
#include <string>
#include <algorithm>
#include <cctype>

using namespace std;

// Validate message
extern "C"
JNIEXPORT jboolean JNICALL
Java_com_example_smartmessagescheduler_MainActivity_validateMessage(
    JNIEnv* env,
    jobject,
    jstring message)
{
    if (message == nullptr)
        return JNI_FALSE;

    const char* text =
        env->GetStringUTFChars(message, nullptr);

    if (text == nullptr)
        return JNI_FALSE;

    string msg(text);

    env->ReleaseStringUTFChars(message, text);

    // Remove extra spaces
    msg.erase(
        msg.begin(),
        find_if(msg.begin(), msg.end(),
        [](unsigned char ch) {
            return !isspace(ch);
        })
    );

    msg.erase(
        find_if(msg.rbegin(), msg.rend(),
        [](unsigned char ch) {
            return !isspace(ch);
        }).base(),
        msg.end()
    );

    return msg.empty() ? JNI_FALSE : JNI_TRUE;
}

// App information
extern "C"
JNIEXPORT jstring JNICALL
Java_com_example_smartmessagescheduler_MainActivity_getAppName(
    JNIEnv* env,
    jobject)
{
    return env->NewStringUTF(
        "Smart Message Scheduler"
    );
}
