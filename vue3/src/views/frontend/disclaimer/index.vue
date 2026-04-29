<template>
  <div class="disclaimer-page">
    <div class="page-header">
      <div class="page-header-inner">
        <div class="page-breadcrumb">
          <router-link to="/home">首页</router-link>
          <span class="separator">&gt;</span>
          <span class="current">版权与免责声明</span>
        </div>
        <div class="page-title-row">
          <h1 class="page-title">
            <span class="deco"><img src="@/assets/icons/bracket-icon.svg" alt="" /></span>
            <span class="title-text">版权与免责声明</span>
            <span class="deco deco-right"><img src="@/assets/icons/bracket-icon.svg" alt="" /></span>
          </h1>
          <div class="title-divider">
            <img src="@/assets/icons/line-left.svg" class="divider-ornament" alt="" />
            <span class="divider-line"></span>
            <img src="@/assets/icons/line-right.svg" class="divider-ornament" alt="" />
          </div>
        </div>
      </div>
    </div>

    <div class="page-body">
      <div class="disclaimer-content">
        <h2 class="site-name">中国非物质文化遗产网 · 中国非物质文化遗产数字博物馆<br/>版权与免责声明</h2>

        <!-- 一、版权声明 -->
        <section class="dc-section">
          <h3 class="section-title"><span class="section-num">一</span>版权声明</h3>

          <div class="sub-section">
            <h4 class="sub-title">（一）</h4>
            <p>本网内除国家颁布的法律文件，注明转载于其他媒体和有明确署名的信息之外，凡注明"来源：中国非物质文化遗产网"或带有中国非物质文化遗产网LOGO、水印的所有文字、图片、音视频内容，以及网站版式、网页设计等，著作权均属"中国非物质文化遗产网 · 中国非物质文化遗产数字博物馆"所有。</p>
            <p>任何单位或个人未经事先书面授权，均不得将以上内容用于任何商业用途，如有未经许可用于商业用途或非法目的而侵害我院（中心）相关著作权甚至影响我院（中心）声誉的，我院（中心）保留追究其法律责任的权利。如需使用相关资料，请提前与我们联系。</p>
            <p>任何单位或个人在以转载、引用、摘编、下载或其他方式复制使用本网站内容时，均须注明相关作者，并标明图片、文章来源为"中国非物质文化遗产网"或"www.ihchina.cn"，否则，中国非物质文化遗产网将依法追究其法律责任。</p>
            <p>未经我院（中心）或相关权利人书面授权，任何单位或个人不得修改所使用的内容。</p>
          </div>

          <div class="sub-section">
            <h4 class="sub-title">（二）</h4>
            <p>作者向中国非物质文化遗产网投稿或寄送约稿，一经采用即视为作者将该作品复制权、信息网络传播权、汇编权等权利长期授予中国非物质文化遗产网，并许可我院（中心）主办的中国非物质文化遗产网、"中国非物质文化遗产保护中心"微信公众号使用投稿作品。</p>
          </div>
        </section>

        <!-- 二、免责声明 -->
        <section class="dc-section">
          <h3 class="section-title"><span class="section-num">二</span>免责声明</h3>

          <div class="sub-section">
            <h4 class="sub-title">（一）</h4>
            <p>本网转载其他媒体稿件只是出于传递更多信息之目的，并不意味着赞同其观点或证实其内容的真实性。如其他单位或个人从本网下载使用，必须保留本网注明的稿件来源，并自负版权等法律责任。如擅自篡改为稿件来源为"中国非物质文化遗产网"，本网将依法追究其责任。如对稿件内容有疑议，请及时与我们联系。</p>
          </div>

          <div class="sub-section">
            <h4 class="sub-title">（二）</h4>
            <p>因网络信息传播需要，本网使用的部分作品是从互联网搜索、转载的，或从第三方或免费资源提供方转载、摘编获得，在授权方面难免出现遗漏。如您对本网相关内容的版权问题存有异议，请您及时与我们联系，并提供您对相关内容拥有著作权的证明文件，我们将及时妥善处理。</p>
          </div>

          <div class="sub-section">
            <h4 class="sub-title">（三）</h4>
            <p>本网站如因系统维护或升级而需暂停服务时，将事先公告。若因线路及非本网站控制范围外的硬件故障或其他不可抗力而导致暂停服务，对于暂停服务期间造成的一切不便，请您见谅。</p>
          </div>
        </section>
      </div>
    </div>
  </div>
</template>

<script setup>
import '@/styles/scroll-header.css'
</script>

<style scoped>
.disclaimer-page { min-height: 100vh; }
.disclaimer-content { max-width: 860px; margin: 0 auto; }
.site-name {
  font-family: 'FZQingKeBenYueSong', 'Noto Serif SC', serif;
  font-size: 22px;
  color: #2C2C2C;
  text-align: center;
  margin: 0 0 40px;
  letter-spacing: 2px;
  line-height: 1.8;
}
.dc-section { margin-bottom: 36px; }
.section-title {
  font-family: 'FZQingKeBenYueSong', 'Noto Serif SC', serif;
  font-size: 18px;
  color: #2C2C2C;
  margin: 0 0 20px;
  display: flex;
  align-items: center;
  gap: 8px;
  letter-spacing: 2px;
}
.section-num {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 28px;
  height: 28px;
  background: #8B1A1A;
  color: #fff;
  font-size: 14px;
  border-radius: 4px;
  flex-shrink: 0;
}
.sub-section { margin-bottom: 20px; }
.sub-title {
  font-size: 15px;
  color: #333;
  font-weight: 600;
  margin: 0 0 8px;
}
.dc-section p {
  font-size: 15px;
  color: #444;
  line-height: 2;
  margin: 0 0 10px;
  text-indent: 2em;
}
</style>
