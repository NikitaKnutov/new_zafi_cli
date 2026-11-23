Vue.component('prisonerfastview', {
    template: `
    <div class="panel panel-info panel-collapsed">
        <div class="panel-heading">
            <h6 class="panel-title">Просмотр</h6>
            <div class="heading-elements panel-nav">
                <ul class="icons-list" v-if="data.reasons && data.reasons.length > 0">
                    <li class="dropdown">
                        <a href="#" class="dropdown-toggle" data-toggle="dropdown" aria-expanded="false">
                            <i class="icon-list-ordered"></i>
                            <span>Действия</span>
                            <span class="caret"></span>
                        </a>
                        <ul class="dropdown-menu dropdown-menu-right">
                            <li v-for="reason in data.reasons">
                                <a v-bind:href="reason.action + '?id=' + data.id">
                                    {{reason.title}}
                                </a>
                            </li>
                        </ul>
                    </li>
                </ul>
            </div>
            <div class="heading-elements">
                <ul class="icons-list hidden">
                    <li><a class="fast-view-collapse" data-action="collapse"></a></li>
                </ul>
            </div>
        </div>
        <div class="panel-body">
             <div id="myCarousel" class="carousel slide" data-ride="carousel" data-interval="false" v-if="attachments">
                <div class="carousel-inner">
                  <div class="item" v-for="(item, index) in attachments" :class="{ 'active' : index === 0}">
                    <img :src="item"/>
                  </div>
                </div>
                <a class="left carousel-control" href="#myCarousel" data-slide="prev" v-if="data.attachments && data.attachments.length > 1">
                  <span class="glyphicon glyphicon-chevron-left"></span>
                  <span class="sr-only">Previous</span>
                </a>
                <a class="right carousel-control" href="#myCarousel" data-slide="next" v-if="data.attachments && data.attachments.length > 1">
                  <span class="glyphicon glyphicon-chevron-right"></span>
                  <span class="sr-only">Next</span>
                </a>
            </div>
            <h5 class="content-group">{{data.fullName}}</h5>
            <p class="content-group">
                <span class="label border-left-info label-striped">{{data.erppUid}}</span>
            </p>
            <p class="content-group">
                <span class="label border-left-primary label-striped">{{data.uid}}</span>
            </p>
            <p class="content-group">
                <span class="label label-primary">{{data.status}}</span>
            </p>
            <p class="content-group">
                <span class="label label-flat border-brown-800 text-brown-800 label-icon">
                    <b>Учреждение:</b> {{data.prisonTitle}}
                </span>
            </p>
            <p class="content-group" v-if="data.prisonCellTitle">
                <span class="label label-flat border-brown text-brown-600 label-icon">
                    <b>Камера:</b> {{data.prisonCellTitle}}
                </span>
            </p>
            <timer ref="restraintTimer" title="Мера пресечения"/>
            <timer ref="quarantineTimer" title="Карантин"/>
            <timer ref="departureTimer" title="Вывод"/>
        </div>
        <div class="panel-footer panel-footer-condensed">
            <div class="heading-elements">
                <a v-if="data.hasAccessToView" v-bind:href="'/prisoner/view?id='+ data.id" class="heading-text">
                    <i class="icon-more2"></i>
                    Подробнее
                </a>
            </div>
        </div>
    </div>
  `,
    data: function () {
        return {
            data: {},
            url: "",
            actions: [],
            attachments: []
        }
    },
    methods: {
        collapse: function () {
            if ($(this.$el).hasClass("panel-collapsed"))
                $(".fast-view-collapse").trigger('click');
        },
        block: function () {
            $(this.$el).block({
                message: '<i class="icon-spinner2 spinner"></i>',
                overlayCSS: {
                    backgroundColor: '#fff',
                    opacity: 0.8,
                    cursor: 'wait',
                    'box-shadow': '0 0 0 1px #ddd'
                },
                css: {
                    border: 0,
                    padding: 0,
                    backgroundColor: 'none'
                }
            });
        },
        unblock: function () {
            $(this.$el).unblock();
        },
        onRowClick: function (prisonerId) {
            let self = this;
            self.collapse();
            self.block();

            $.ajax({
                url: "/api/prisoner/" + prisonerId,
                success: function (data) {
                    self.data = data;
                    self.attachments = [];

                    $(".item").removeClass("active").first().addClass("active");

                    for (let i = 0; i < data.attachments.length; i++)
                        self.attachments.push("/api/attachment/img/" + data.attachments[i].id + "/" + data.attachments[i].uid + ".png");

                    if (data && data.photo)
                        self.attachments.unshift("data:image/png;base64," + data.photo);

                    else if (!data.attachments.length)
                        self.attachments.unshift("/assets/images/avatar.png?1");

                    self.$refs.restraintTimer.expire(data.restraintTtl);
                    self.$refs.quarantineTimer.expire(data.quarantineTtl);
                    self.$refs.departureTimer.expire(data.departureTtl);

                    self.unblock();
                }
            });
        }
    }
});