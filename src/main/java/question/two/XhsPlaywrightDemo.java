package question.two;

import com.microsoft.playwright.*;
import com.microsoft.playwright.options.LoadState;

import java.util.Arrays;
import java.util.List;

@SuppressWarnings("all")
public class XhsPlaywrightDemo {

    // 笔记链接
    private static final String TARGET_NOTE_URL = "https://www.xiaohongshu.com/explore/65fab302000000001203fbb3?xsec_token=ABpcm5NdppcGLD5xsjr0BdRuR1fCylHtH7qEiq4MSEN1M=&xsec_source=pc_search&source=unknown";

    private static final List<String> KEYWORDS = Arrays.asList("电商");
    private static final String REPLY_CONTENT = "111";
    private static final String BROWSER_TYPE = "chrome";

    public static void main(String[] args) {
        // 使用 try-with-resources 确保正常结束时关闭浏览器
        try (Playwright playwright = Playwright.create()) {

            // 启动配置
            // 使用本机安装的 Google Chrome
            Browser browser = playwright.chromium().launch(new BrowserType.LaunchOptions()
                    .setChannel(BROWSER_TYPE)  // 指定为 chrome
                    .setHeadless(false) // 有界面
                    .setSlowMo(50));    // 动作间隔，防风控

            // 创建上下文
            BrowserContext context = browser.newContext(new Browser.NewContextOptions().setViewportSize(null));
            Page page = context.newPage();

            try {
                // ================= 业务逻辑开始 =================
                System.out.println(">>> 正在打开小红书首页...");
                page.navigate("https://www.xiaohongshu.com");

                // --- 登录等待 ---
                System.out.println(">>> 请扫码登录 (限时 30 秒)...");
                try {
                    // 等待头像出现
                    page.waitForSelector(".reds-img", new Page.WaitForSelectorOptions().setTimeout(30000));
                    System.out.println(">>> 登录成功！");
                } catch (Exception e) {
                    System.out.println(">>> 登录等待超时或已登录，尝试继续...");
                }

                System.out.println(">>> 跳转到笔记...");
                page.navigate(TARGET_NOTE_URL);

                // HTML 结构加载完就行，不用管图片视频有没有全部下完
                page.waitForLoadState(LoadState.DOMCONTENTLOADED);

                // 等待笔记的正文内容出现，证明页面已经渲染出来了
                try {
                    System.out.println(">>> 等待页面元素渲染...");
                    page.waitForSelector(".content", new Page.WaitForSelectorOptions().setTimeout(10000));
                } catch (Exception e) {
                    System.out.println(">>> 警告: 等待正文元素超时，尝试直接滚动...");
                }

                // --- 滚动加载 ---
                Locator rightContent = page.locator(".note-content, .desc").first();

                // 如果找不到 .note-content，尝试找评论容器，确保鼠标在右边就行
                if (rightContent.count() == 0) {
                    rightContent = page.locator(".interaction-container").first();
                }

                // 移动鼠标悬停在上面
                rightContent.hover();
                System.out.println(">>> 鼠标已悬停至右侧区域");

                // 开始滚动
                for (int i = 0; i < 3; i++) { // 稍微多滚几次
                    page.mouse().wheel(0, 2000); // 加大每次滚动的距离

                    // 稍微停顿，给数据加载留时间
                    page.waitForTimeout(1000);
                }

                boolean replied = false;

                for (String keyword : KEYWORDS) {
                    if (replied) {
                        break;
                    }
                    System.out.println(">>> 搜索关键词: " + keyword);

                    // 找到所有的 <div class="right">，筛选出里面包含 keyword 的那个
                    Locator targetContainer = page.locator(".right")
                            .filter(new Locator.FilterOptions().setHasText(keyword));
                    int count = targetContainer.count();
                    System.out.println(">>> 找到 " + count + " 个匹配项");

                    for (int i = 0; i < count; i++) {
                        System.out.println(">>> 正在处理第 " + (i + 1) + " 个目标...");
                        // 使用 nth(i) 获取第 i 个元素
                        Locator currentComment = targetContainer.nth(i);
                        currentComment.scrollIntoViewIfNeeded();

                        // 高亮方便演示
                        currentComment.evaluate("element => element.style.border = '2px solid red'");
                        page.waitForTimeout(500);

                        // 在父容器里找回复图标
                        Locator replyBtn = currentComment.locator(".reply.icon-container").first();

                        if (replyBtn.isVisible()) {
                            replyBtn.click();
                            System.out.println(">>> 点击了回复图标");

                            // ID 定位输入框并打字
                            Locator inputBox = page.locator("#content-textarea");
                            inputBox.click(); // 聚焦

                            // 不用 fill，用 pressSequentially 模拟逐字输入
                            // 这样能确保触发网页的 JS 事件，让“发送”按钮变亮
                            inputBox.pressSequentially(REPLY_CONTENT, new Locator.PressSequentiallyOptions().setDelay(100));
                            System.out.println(">>> 模拟打字完成");

                            // 点击发送
                            Locator sendBtn = page.locator(".btn.submit");
                            sendBtn = page.locator(".btn.cancel");

                            if (sendBtn.isVisible()) {
                                sendBtn.click();
                                System.out.println(">>> 点击了发送按钮");
                                replied = true;
                                page.waitForTimeout(2000); // 等待发送完成
                            } else {
                                System.out.println(">>> 发送按钮不可见（可能输入未触发激活）");
                            }
                        }
                    }
                }

                if (!replied) {
                    System.out.println(">>> 未找到目标或未执行回复");
                }

                // 演示结束暂停
                page.waitForTimeout(1000);

            } catch (Exception e) {
                e.printStackTrace();
            } finally {
                // 确保关闭
                System.out.println(">>> 关闭浏览器资源...");
                context.close();
                browser.close();
            }
        }
    }
}